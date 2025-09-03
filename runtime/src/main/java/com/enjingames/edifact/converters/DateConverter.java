package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.BiFunction;

/**
 * Converter for EDIFACT date elements.
 * <p>
 * Supports deserialization and serialization of {@link Date} objects based on a date format string
 * provided dynamically through a {@link BiFunction}.
 * </p>
 */
public class DateConverter implements FieldConverter<Date> {

  /**
   * A function that produces the date format pattern string based on the EDIFACT element metadata
   * and processing context.
   */
  final BiFunction<ElementInfo, EdifactContext, String> formatter;

  /**
   * Constructs a DateConverter with the given formatter function.
   *
   * @param formatter a function that returns a date format string given the EDIFACT element info
   *                  and context
   */
  public DateConverter(BiFunction<ElementInfo, EdifactContext, String> formatter) {
    this.formatter = formatter;
  }

  /**
   * Deserializes a {@link Date} from the given character sequence using the date format pattern
   * returned by the formatter function.
   *
   * @param edifactElement the metadata of the EDIFACT element
   * @param charSequence   the input character sequence representing the date
   * @param context        the EDIFACT processing context
   * @return the parsed {@link Date} object, or null if input is null or empty
   * @throws RuntimeException if the input cannot be parsed as a date
   */
  @Override
  public Date deserialize(ElementInfo edifactElement, CharSequence charSequence,
                          EdifactContext context) throws ParseException {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }

    return new SimpleDateFormat(formatter.apply(edifactElement, context)).parse(
        charSequence.toString());
  }

  /**
   * Serializes the given {@link Date} object to a string using the date format pattern returned
   * by the formatter function, and appends it to the provided builder.
   *
   * @param builder        the output Appendable to write to
   * @param edifactElement the metadata of the EDIFACT element
   * @param context        the EDIFACT processing context
   * @param value          the Date to serialize; if null, nothing is appended
   * @throws RuntimeException if an I/O error occurs during writing
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Date value) throws IOException {
    if (value == null) {
      return;
    }

    DateFormat dateFormat = new SimpleDateFormat(formatter.apply(edifactElement, context));
    builder.append(dateFormat.format(value));
  }
}
