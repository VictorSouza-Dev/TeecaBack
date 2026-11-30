package shared.filter;

import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.ReaderInterceptor;
import jakarta.ws.rs.ext.ReaderInterceptorContext;

import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Copia, para a auditoria (R5), até {@link AuditSanitizer#MAX_PAYLOAD_BYTES} do corpo textual
 * enquanto ele é lido pela aplicação. O corpo entregue ao endpoint não é alterado.
 * Multipart e binários não passam por aqui: o {@link AuditFilter} grava apenas uma descrição deles.
 */
@Provider
public class AuditPayloadInterceptor implements ReaderInterceptor {

    static final String PAYLOAD_KEY = "teca.audit.payload";

    record CapturedPayload(byte[] body, long totalBytes, boolean overflow, String contentType) {
    }

    @Inject
    CurrentVertxRequest currentRequest;

    @Override
    public Object aroundReadFrom(ReaderInterceptorContext context) throws IOException {
        var routing = currentRequest.getCurrent();
        var contentType = context.getHeaders().getFirst(HttpHeaders.CONTENT_TYPE);

        if (routing == null || !AuditSanitizer.isTextual(contentType)) return context.proceed();

        var capture = new CapturingInputStream(context.getInputStream());
        context.setInputStream(capture);

        try {
            return context.proceed();
        } finally {
            capture.drainUpToLimit();
            routing.put(PAYLOAD_KEY, new CapturedPayload(
                    capture.captured.toByteArray(), capture.total, capture.overflow, contentType));
        }
    }

    private static final class CapturingInputStream extends FilterInputStream {

        private final ByteArrayOutputStream captured = new ByteArrayOutputStream();
        private long total;
        private boolean overflow;

        CapturingInputStream(InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            int value = super.read();

            if (value >= 0) keep(new byte[]{(byte) value}, 0, 1);

            return value;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int count = super.read(buffer, offset, length);

            if (count > 0) keep(buffer, offset, count);

            return count;
        }

        @Override
        public boolean markSupported() {
            return false;
        }

        /** O leitor pode parar antes do fim; lê o restante (até o limite) só para saber se coube. */
        void drainUpToLimit() {
            if (overflow) return;

            try {
                var buffer = new byte[1024];

                while (!overflow && read(buffer, 0, buffer.length) > 0) {
                    // apenas contabiliza
                }
            } catch (IOException ignored) {
                // corpo já consumido ou conexão encerrada: grava o que foi capturado
            }
        }

        private void keep(byte[] buffer, int offset, int count) {
            total += count;

            int room = AuditSanitizer.MAX_PAYLOAD_BYTES - captured.size();

            if (count > room) {
                overflow = true;
                captured.reset();
                return;
            }

            if (!overflow) captured.write(buffer, offset, count);
        }
    }
}
