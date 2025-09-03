package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.BiFunction;

/**
 * Converter implementation for {@link LocalDateTime} type. Handles serialization and
 * deserialization of LocalDateTime values using a dynamic date-time format pattern provided via a
 * formatter function.
 */
public class LocalDateTimeConverter implements FieldConverter<LocalDateTime> {

  /**
   * A function that returns the date-time format pattern as a string based on the element info
   * and context.
   */
  final BiFunction<ElementInfo, EdifactContext, String> formatter;

  /**
   * Constructs a LocalDateTimeConverter with the given formatter function.
   *
   * @param formatter a function that supplies the date-time format pattern for
   *                  serialization/deserialization
   */
  public LocalDateTimeConverter(BiFunction<ElementInfo, EdifactContext, String> formatter) {
    this.formatter = formatter;
  }

  /**
   * Serializes the given LocalDateTime value into its string representation according to the
   * format pattern obtained from the formatter.
   *
   * @param builder        the Appendable to append the serialized value to
   * @param edifactElement metadata describing the EDIFACT element
   * @param context        the EDIFACT context providing parameters
   * @param value          the LocalDateTime value to serialize; if null, nothing is appended
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        LocalDateTime value) throws IOException {
    if (value == null) {
      return;
    }

    String pattern = formatter.apply(edifactElement, context);
    builder.append(value.format(DateTimeFormatter.ofPattern(pattern)));
  }

  /**
   * Deserializes a LocalDateTime value from the given character sequence using the format pattern
   * obtained from the formatter.
   *
   * @param edifactElement metadata describing the EDIFACT element
   * @param charSequence   the textual representation of the date-time
   * @param context        the EDIFACT context providing parameters
   * @return the parsed LocalDateTime value, or null if the input is null or empty
   */
  @Override
  public LocalDateTime deserialize(ElementInfo edifactElement, CharSequence charSequence,
                                   EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }
    return LocalDateTime.parse(charSequence.toString(),
        DateTimeFormatter.ofPattern(formatter.apply(edifactElement, context)));
  }
}
