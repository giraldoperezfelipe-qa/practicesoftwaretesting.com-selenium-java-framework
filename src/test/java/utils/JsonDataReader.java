package utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

public final class JsonDataReader {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    //Deserialize into a class POJO, directly
    public static <T> T readFromResource(String resourcePath, Class<T> targetType) {
        try (InputStream is = JsonDataReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Test resource not found: " + resourcePath);
            }
            return MAPPER.readValue(is, targetType);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize JSON resource: " + resourcePath, e);
        }
    }

    //Deserialize into a List or Map, with type of the POJO class
    public static <T> T readFromResource(String resourcePath, TypeReference<T> typeReference) {
        try (InputStream is = JsonDataReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Test resource not found: " + resourcePath);
            }
            return MAPPER.readValue(is, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize JSON resource: " + resourcePath, e);
        }
    }
}