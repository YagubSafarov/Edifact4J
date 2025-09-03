package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Converter for EDIFACT elements representing {@link LocalTime} values.
 * Handles deserialization from {@link CharSequence} to {@link LocalTime} and serialization
 * from {@link LocalTime} to EDIFACT output.
 * Uses a {@link BiFunction} to dynamically obtain the time pattern for each element based
 * on its metadata and the EDIFACT context. Internally caches {@link DateTimeFormatter}
 * instances for performance.
 */
public class LocalTimeConverter implements FieldConverter<LocalTime> {

  /**
   * Function to obtain the date-time pattern for a given element and context.
   */
  final BiFunction<ElementInfo, EdifactContext, String> formatter;

  /**
   * Cache of {@link DateTimeFormatter} instances keyed by pattern.
   */
  private final Map<String, DateTimeFormatter> cache = new HashMap<>();

  /**
   * Constructs a LocalTimeConverter with the given formatter function.
   *
   * @param formatter a function that takes an {@link ElementInfo} and {@link EdifactContext}
   *                  and returns a time pattern string (e.g., "HHmmss")
   */
  public LocalTimeConverter(BiFunction<ElementInfo, EdifactContext, String> formatter) {
    this.formatter = formatter;
  }

  /**
   * Returns a cached {@link DateTimeFormatter} for the given pattern, creating it if needed.
   *
   * @param pattern the time pattern string
   * @return the {@link DateTimeFormatter} instance
   */
  private DateTimeFormatter getFormatter(String pattern) {
    return cache.computeIfAbsent(pattern, DateTimeFormatter::ofPattern);
  }

  /**
   * Deserializes a {@link LocalTime} value from the given EDIFACT element and character sequence.
   *
   * @param edifactElement the metadata of the EDIFACT element
   * @param charSequence   the character sequence containing the serialized time
   * @param context        the EDIFACT processing context
   * @return the deserialized {@link LocalTime} value, or null if input is null or empty
   */
  @Override
  public LocalTime deserialize(ElementInfo edifactElement, CharSequence charSequence,
                               EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }
    String pattern = formatter.apply(edifactElement, context);
    return LocalTime.parse(charSequence, getFormatter(pattern));
  }

  /**
   * Serializes a {@link LocalTime} value into the EDIFACT output.
   *
   * @param builder        the {@link Appendable} to write the serialized value to
   * @param edifactElement the metadata of the EDIFACT element
   * @param context        the EDIFACT processing context
   * @param value          the {@link LocalTime} value to serialize; if null, nothing is appended
   * @throws IOException if writing to the builder fails
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        LocalTime value) throws IOException {
    if (value == null) {
      return;
    }
    String pattern = formatter.apply(edifactElement, context);
    builder.append(value.format(getFormatter(pattern)));
  }
}