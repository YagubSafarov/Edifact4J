package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

/**
 * Converter implementation for {@link LocalDate} type.
 * Handles serialization and deserialization of
 * LocalDate values using a dynamic date format pattern provided via a formatter function.
 */
public class LocalDateConverter implements FieldConverter<LocalDate> {
  final BiFunction<ElementInfo, EdifactContext, String> formatter;
  private final Map<String, DateTimeFormatter> formatterCache = new ConcurrentHashMap<>();

  /**
   * Creates a new {@code LocalDateConverter} with the specified formatter function.
   *
   * @param formatter a function that takes {@link ElementInfo} and {@link EdifactContext}
   *                  and returns a date pattern string (e.g., "yyyyMMdd")
   */
  public LocalDateConverter(BiFunction<ElementInfo, EdifactContext, String> formatter) {
    this.formatter = formatter;
  }

  @Override
  public LocalDate deserialize(ElementInfo edifactElement, CharSequence charSequence,
                               EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }

    String pattern = formatter.apply(edifactElement, context);
    DateTimeFormatter dtFormatter = formatterCache
        .computeIfAbsent(pattern, DateTimeFormatter::ofPattern);

    return LocalDate.parse(charSequence, dtFormatter);
  }

  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        LocalDate value) throws IOException {
    if (value == null) {
      return;
    }

    String pattern = formatter.apply(edifactElement, context);
    DateTimeFormatter dtFormatter = formatterCache
        .computeIfAbsent(pattern, DateTimeFormatter::ofPattern);

    builder.append(value.format(dtFormatter));
  }
}
