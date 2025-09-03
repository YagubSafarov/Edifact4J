package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;

/**
 * Converter implementation for {@link Integer} type. Handles serialization and deserialization of
 * integer values according to EDIFACT formatting rules.
 */
public class IntegerConverter implements FieldConverter<Integer> {

  /**
   * Default constructor for IntegerConverter.
   */
  public IntegerConverter() {
    // no-op
  }

  /**
   * Deserializes an {@link Integer} value from the given character sequence. If the EDIFACT
   * decimal notation character is not '.', it replaces it before parsing.
   *
   * @param edifactElement metadata describing the EDIFACT element
   * @param charSequence   the textual representation of the integer value
   * @param context        the EDIFACT context providing parameters like decimal notation
   * @return the parsed {@link Integer} value, or {@code null} if input is null or empty
   */
  @Override
  public Integer deserialize(ElementInfo edifactElement, CharSequence charSequence,
                             EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }

    char decimal = context.getEdifactParameters().getDecimalNotation();
    String normalized = (decimal == '.') ? charSequence.toString()
        : charSequence.toString().replace(decimal, '.');

    return Integer.parseInt(normalized);
  }

  /**
   * Serializes the given {@link Integer} value to its string representation.
   *
   * @param builder        the appendable to write the serialized value to
   * @param edifactElement metadata describing the EDIFACT element
   * @param context        the EDIFACT context
   * @param value          the integer value to serialize; if null, nothing is appended
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Integer value) throws IOException {
    if (value == null) {
      return;
    }

    builder.append(value.toString());
  }
}
