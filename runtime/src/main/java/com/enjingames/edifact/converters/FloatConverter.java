package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;

/**
 * Converter implementation for {@link Float} type. Handles serialization and deserialization of
 * float values according to EDIFACT formatting rules, including proper handling of decimal notation
 * character.
 */
public class FloatConverter implements FieldConverter<Float> {

  /**
   * Default constructor for FloatConverter.
   */
  public FloatConverter() {
    // no-op
  }

  /**
   * Deserializes a {@link Float} value from the given character sequence, replacing the EDIFACT
   * decimal notation character with '.' if necessary.
   *
   * @param edifactElement metadata describing the EDIFACT element
   * @param charSequence   the textual representation of the float value
   * @param context        the EDIFACT context providing parameters like decimal notation
   * @return the parsed {@link Float} value, or {@code null} if input is null or empty
   */
  @Override
  public Float deserialize(ElementInfo edifactElement, CharSequence charSequence,
                           EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }

    char decimal = context.getEdifactParameters().getDecimalNotation();
    String normalized = (decimal == '.') ? charSequence.toString()
        : charSequence.toString().replace(decimal, '.');

    return Float.parseFloat(normalized);
  }

  /**
   * Serializes the given {@link Float} value into its EDIFACT string representation, replacing
   * '.' with the EDIFACT decimal notation character if necessary.
   *
   * @param builder        the appendable to write the serialized value to
   * @param edifactElement metadata describing the EDIFACT element
   * @param context        the EDIFACT context providing parameters like decimal notation
   * @param value          the float value to serialize; if null, nothing is appended
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Float value) throws IOException {
    if (value == null) {
      return;
    }

    String s = Float.toString(value);
    char decimal = context.getEdifactParameters().getDecimalNotation();

    if (decimal != '.') {
      s = s.replace('.', decimal);
    }

    builder.append(s);
  }
}
