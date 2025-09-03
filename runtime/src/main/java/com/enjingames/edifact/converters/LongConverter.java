package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;

/**
 * Converter implementation for {@link Long} type.
 * Handles serialization and deserialization of Long values, including support for negative values
 * and normalization of decimal notation.
 */
public class LongConverter implements FieldConverter<Long> {

  /**
   * Creates a new {@code LongConverter} instance.
   */
  public LongConverter() {
    // No initialization required
  }

  /**
   * Serializes the given Long value into its string representation. Supports negative values by
   * prepending a minus sign.
   *
   * @param builder        the Appendable to append the serialized value to
   * @param edifactElement metadata describing the EDIFACT element
   * @param context        the EDIFACT context providing parameters
   * @param value          the Long value to serialize; if null, nothing is appended
   * @throws IOException if an I/O error occurs while appending
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Long value) throws IOException {
    if (value == null) {
      return;
    }
    builder.append(value.toString());
  }

  /**
   * Deserializes a Long value from the given character sequence, normalizing the decimal notation
   * if necessary according to the EDIFACT parameters.
   *
   * @param edifactElement metadata describing the EDIFACT element
   * @param charSequence   the textual representation of the value
   * @param context        the EDIFACT context providing parameters
   * @return the parsed Long value, or null if the input is null or empty
   */
  @Override
  public Long deserialize(ElementInfo edifactElement, CharSequence charSequence,
                          EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }

    char decimal = context.getEdifactParameters().getDecimalNotation();
    String normalized = (decimal == '.') ? charSequence.toString()
        : charSequence.toString().replace(decimal, '.');

    return Long.parseLong(normalized);
  }
}
