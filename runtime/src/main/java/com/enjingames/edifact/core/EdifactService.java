package com.enjingames.edifact.core;

import com.enjingames.edifact.converters.ByteConverter;
import com.enjingames.edifact.converters.CharacterConverter;
import com.enjingames.edifact.converters.DateConverter;
import com.enjingames.edifact.converters.DoubleConverter;
import com.enjingames.edifact.converters.FieldConverter;
import com.enjingames.edifact.converters.FloatConverter;
import com.enjingames.edifact.converters.IntegerConverter;
import com.enjingames.edifact.converters.LocalDateConverter;
import com.enjingames.edifact.converters.LocalDateTimeConverter;
import com.enjingames.edifact.converters.LocalTimeConverter;
import com.enjingames.edifact.converters.LongConverter;
import com.enjingames.edifact.converters.ShortConverter;
import com.enjingames.edifact.converters.StringConverter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Interface representing a service that provides EDIFACT field converters and formatting logic.
 */
public interface EdifactService {

  /**
   * Returns a map of default field converters for basic types. Converters are cached statically
   * to avoid repeated instantiation.
   *
   * @return a map of {@link Class} to {@link FieldConverter} for basic supported types
   */
  default Map<Class<?>, FieldConverter<?>> getFieldConverters() {
    if (FieldDeserializerCache.CACHE.isEmpty()) {
      FieldDeserializerCache.CACHE.put(String.class, new StringConverter());
      FieldDeserializerCache.CACHE.put(Integer.class, new IntegerConverter());
      FieldDeserializerCache.CACHE.put(Float.class, new FloatConverter());
      FieldDeserializerCache.CACHE.put(Double.class, new DoubleConverter());
      FieldDeserializerCache.CACHE.put(Long.class, new LongConverter());
      FieldDeserializerCache.CACHE.put(LocalDate.class,
          new LocalDateConverter(this::getFormatter));
      FieldDeserializerCache.CACHE.put(LocalTime.class,
          new LocalTimeConverter(this::getFormatter));
      FieldDeserializerCache.CACHE.put(LocalDateTime.class,
          new LocalDateTimeConverter(this::getFormatter));
      FieldDeserializerCache.CACHE.put(Date.class, new DateConverter(this::getFormatter));
      FieldDeserializerCache.CACHE.put(Character.class, new CharacterConverter());
      FieldDeserializerCache.CACHE.put(Byte.class, new ByteConverter());
      FieldDeserializerCache.CACHE.put(Short.class, new ShortConverter());
    }
    return FieldDeserializerCache.CACHE;
  }

  /**
   * Returns the date format string to be used for a given element and context. By default,
   * retrieves the format from the element itself.
   *
   * @param element The EDIFACT element
   * @param context The current EDIFACT parsing context
   * @return Format string (e.g., "yyyyMMdd")
   */
  default String getFormatter(ElementInfo element, EdifactContext context) {
    return element.getFormat();
  }

  /**
   * Inner static class to hold a cache of field converters.
   * <p>This class is not intended to be instantiated.</p>
   */
  class FieldDeserializerCache {

    /** Cache for mapping Java types to their EDIFACT field converters. */
    private static final Map<Class<?>, FieldConverter<?>> CACHE = new HashMap<>();

    /**
     * Private constructor to prevent instantiation.
     */
    private FieldDeserializerCache() {
    }
  }

  /**
   * Finds and returns the appropriate FieldConverter for the given class type.
   *
   * @param clazz The class to find the converter for
   * @param <T>   The type parameter
   * @return A FieldConverter for the type, or {@code null} if none is found
   */
  @SuppressWarnings("unchecked")
  default <T> FieldConverter<T> findFieldConverter(Class<T> clazz) {
    return (FieldConverter<T>) getFieldConverters().get(clazz);
  }
}
