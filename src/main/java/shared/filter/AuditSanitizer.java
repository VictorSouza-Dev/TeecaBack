package shared.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import io.vertx.core.MultiMap;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Remove dados sensíveis do que a auditoria (R5) grava: headers, query string e payload.
 * Tudo o que não puder ser sanitizado com segurança é omitido, nunca gravado em claro.
 */
final class AuditSanitizer {

    static final String MASK = "[REMOVIDO]";

    /** Bytes do corpo capturados para a auditoria; corpos maiores não são gravados. */
    static final int MAX_PAYLOAD_BYTES = 8 * 1024;

    private static final int MAX_STORED_LENGTH = 16 * 1024;
    private static final int MAX_HEADERS = 64;
    private static final int MAX_HEADER_VALUE_LENGTH = 1024;

    private static final ObjectMapper JSON = new ObjectMapper();

    /** Headers cujo valor é sempre credencial. */
    private static final List<String> SENSITIVE_HEADERS = List.of(
            "authorization", "proxy-authorization", "cookie", "set-cookie");

    /** Trechos que, no nome de um campo, header ou parâmetro, indicam valor sensível. */
    private static final List<String> SENSITIVE_NAME_PARTS = List.of(
            "password", "passwd", "senha", "token", "secret", "credential", "authorization",
            "cookie", "session", "apikey", "privatekey", "cvv", "cardnumber");

    private static final Pattern JWT = Pattern.compile(
            "eyJ[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]*");
    private static final Pattern BEARER = Pattern.compile("(?i)\\b(bearer|basic)\\s+[A-Za-z0-9._~+/=-]+");

    private AuditSanitizer() {
    }

    static boolean isSensitiveName(String name) {
        if (name == null) return false;

        var normalized = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");

        return SENSITIVE_NAME_PARTS.stream().anyMatch(normalized::contains);
    }

    static String maskSecrets(String value) {
        if (value == null) return null;

        var masked = JWT.matcher(value).replaceAll(MASK);

        return BEARER.matcher(masked).replaceAll("$1 " + MASK);
    }

    /** Headers como objeto JSON; valores de headers sensíveis são substituídos por {@link #MASK}. */
    static String headers(MultiMap headers) {
        var result = new LinkedHashMap<String, String>();

        for (var name : headers.names()) {
            if (result.size() >= MAX_HEADERS) {
                result.put("…", "demais headers omitidos");
                break;
            }

            var key = name.toLowerCase(Locale.ROOT);
            String value;

            if (SENSITIVE_HEADERS.contains(key) || isSensitiveName(key)) {
                value = MASK;
            } else {
                value = sanitizeHeaderValue(key, String.join(", ", headers.getAll(name)));
            }

            result.put(key, value);
        }

        return write(result);
    }

    private static String sanitizeHeaderValue(String name, String value) {
        if (name.equals("referer")) {
            var query = value.indexOf('?');

            if (query >= 0) value = value.substring(0, query + 1) + queryString(value.substring(query + 1));
        }

        return limit(maskSecrets(value), MAX_HEADER_VALUE_LENGTH);
    }

    /** Query string (sem o "?") com os valores de parâmetros sensíveis substituídos. */
    static String queryString(String query) {
        if (query == null || query.isEmpty()) return null;

        return maskSecrets(formEncoded(query));
    }

    /**
     * Payload de texto para gravação. JSON e formulários são mascarados campo a campo;
     * conteúdo que não pode ser interpretado com segurança é omitido.
     */
    static String payload(byte[] body, long totalBytes, boolean overflow, String contentType) {
        if (totalBytes == 0) return null;

        if (overflow) {
            return "[payload omitido: maior que o limite de " + MAX_PAYLOAD_BYTES + " bytes]";
        }

        var type = mediaType(contentType);
        var text = new String(body, StandardCharsets.UTF_8);

        if (type.equals("application/json") || type.endsWith("+json")) {
            try {
                return limit(JSON.writeValueAsString(sanitize(JSON.readTree(text))), MAX_STORED_LENGTH);
            } catch (JsonProcessingException ex) {
                return "[payload omitido: JSON inválido, " + totalBytes + " bytes]";
            }
        }

        if (type.equals("application/x-www-form-urlencoded")) {
            return limit(maskSecrets(formEncoded(text)), MAX_STORED_LENGTH);
        }

        if (type.startsWith("text/")) {
            return limit(maskSecrets(text), MAX_STORED_LENGTH);
        }

        return omitted(contentType, totalBytes);
    }

    /** Descrição gravada no lugar de corpos que não são texto (multipart, imagens, binários). */
    static String omitted(String contentType, long bytes) {
        var type = contentType == null || contentType.isBlank() ? "tipo desconhecido" : mediaType(contentType);

        return "[conteúdo não textual omitido: " + type + (bytes > 0 ? ", " + bytes + " bytes" : "") + "]";
    }

    static boolean isTextual(String contentType) {
        var type = mediaType(contentType);

        return type.equals("application/json") || type.endsWith("+json")
                || type.equals("application/x-www-form-urlencoded") || type.startsWith("text/");
    }

    private static String mediaType(String contentType) {
        if (contentType == null) return "";

        var separator = contentType.indexOf(';');
        var type = separator >= 0 ? contentType.substring(0, separator) : contentType;

        return type.trim().toLowerCase(Locale.ROOT);
    }

    private static JsonNode sanitize(JsonNode node) {
        if (node instanceof ObjectNode object) {
            var fields = new ArrayList<String>();

            object.fieldNames().forEachRemaining(fields::add);

            for (var field : fields) {
                object.set(field, isSensitiveName(field) ? TextNode.valueOf(MASK) : sanitize(object.get(field)));
            }
        } else if (node instanceof ArrayNode array) {
            for (int i = 0; i < array.size(); i++) {
                array.set(i, sanitize(array.get(i)));
            }
        } else if (node.isTextual()) {
            return TextNode.valueOf(maskSecrets(node.asText()));
        }

        return node;
    }

    private static String formEncoded(String text) {
        var parts = text.split("&", -1);
        var result = new StringBuilder();

        for (int i = 0; i < parts.length; i++) {
            if (i > 0) result.append('&');

            var pair = parts[i];
            var separator = pair.indexOf('=');
            var name = separator >= 0 ? pair.substring(0, separator) : pair;
            if (separator >= 0 && isSensitiveName(decode(name))) {
                result.append(name).append('=').append(MASK);
            } else {
                result.append(pair);
            }
        }

        return result.toString();
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            return value;
        }
    }

    private static String write(Map<String, String> values) {
        try {
            return JSON.writeValueAsString(values);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    private static String limit(String value, int length) {
        if (value == null || value.length() <= length) return value;

        return value.substring(0, length) + "…[truncado]";
    }
}
