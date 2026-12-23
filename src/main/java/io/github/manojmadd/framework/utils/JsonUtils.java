package io.github.manojmadd.framework.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.manojmadd.framework.exceptions.FrameworkException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** Jackson behind one door: JSON test data in, typed objects out. */
public final class JsonUtils {

  private static final ObjectMapper MAPPER =
      new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

  private JsonUtils() {}

  public static <T> T read(String classpathResource, Class<T> type) {
    try (InputStream in = open(classpathResource)) {
      return MAPPER.readValue(in, type);
    } catch (IOException e) {
      throw new FrameworkException("Cannot parse " + classpathResource, e);
    }
  }

  public static <T> List<T> readList(String classpathResource, Class<T> elementType) {
    try (InputStream in = open(classpathResource)) {
      return MAPPER.readValue(
          in, MAPPER.getTypeFactory().constructCollectionType(List.class, elementType));
    } catch (IOException e) {
      throw new FrameworkException("Cannot parse " + classpathResource, e);
    }
  }

  public static <T> T read(String classpathResource, TypeReference<T> type) {
    try (InputStream in = open(classpathResource)) {
      return MAPPER.readValue(in, type);
    } catch (IOException e) {
      throw new FrameworkException("Cannot parse " + classpathResource, e);
    }
  }

  public static JsonNode tree(String json) {
    try {
      return MAPPER.readTree(json);
    } catch (IOException e) {
      throw new FrameworkException("Invalid JSON: " + json, e);
    }
  }

  public static String toJson(Object value) {
    try {
      return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(value);
    } catch (IOException e) {
      throw new FrameworkException("Cannot serialise " + value, e);
    }
  }

  private static InputStream open(String resource) {
    InputStream in = JsonUtils.class.getClassLoader().getResourceAsStream(resource);
    if (in == null) {
      throw new FrameworkException("Resource not found on classpath: " + resource);
    }
    return in;
  }
}
