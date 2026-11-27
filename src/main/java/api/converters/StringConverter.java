package api.converters;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import io.quarkus.jackson.ObjectMapperCustomizer;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.util.regex.Pattern;

@Singleton
public class StringConverter implements ObjectMapperCustomizer {

    private static final Pattern EXTRA_WHITESPACE = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    @Override
    public void customize(ObjectMapper objectMapper) {
        System.out.println("Cheguei aqui");

        var module = new SimpleModule();

        module.addDeserializer(String.class, new JsonDeserializer<String>() {

            @Override
            public String deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
                var value = jsonParser.getValueAsString();

                if(value == null)
                    return null;

                value = value.trim();

                return EXTRA_WHITESPACE.matcher(value).replaceAll(" ");
            }
        });

        objectMapper.registerModule(module);
    }
}
