package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;

/**
 * Converter for EDIFACT double (floating-point) elements.
 * <p>
 * Handles deserialization and serialization of {@link Double} values, considering the EDIFACT
 * decimal notation which may differ from the standard dot '.' separator.
 * </p>
 */
public class DoubleConverter implements FieldConverter<Double> {

  /**
   * Default constructor for DoubleConverter.
   */
  public DoubleConverter() {
    // no-op
  }

  /**
   * Deserializes a {@link Double} value from the given character sequence.
   * <p>
   * Converts the EDIFACT decimal notation to the standard dot '.' if needed before parsing.
   * </p>
   *
   * @param edifactElement the metadata of the EDIFACT element
   * @param charSequence   the character sequence representing the double value
   * @param context        the EDIFACT processing context providing parameters like decimal
   *                       notation
   * @return the parsed {@link Double}, or null if input is null or empty
   * @throws NumberFormatException if the input cannot be parsed as a double
   */
  @Override
  public Double deserialize(ElementInfo edifactElement, CharSequence charSequence,
                            EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }

    char decimal = context.getEdifactParameters().getDecimalNotation();

    // If decimal separator is not '.', replace it with '.' for standard parsing
    String normalized = (decimal == '.') ? charSequence.toString()
        : charSequence.toString().replace(decimal, '.');

    return Double.parseDouble(normalized);
  }

  /**
   * Serializes the given {@link Double} value to a string, replacing the standard decimal dot '.'
   * with the EDIFACT decimal notation if different, and appends it to the provided builder.
   *
   * @param builder        the output Appendable to write the serialized value to
   * @param edifactElement the metadata of the EDIFACT element
   * @param context        the EDIFACT processing context providing parameters like decimal
   *                       notation
   * @param value          the {@link Double} value to serialize; if null, nothing is appended
   * @throws RuntimeException if an I/O error occurs during writing
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Double value) throws IOException {
    if (value == null) {
      return;
    }

    String s = Double.toString(value);
    char decimal = context.getEdifactParameters().getDecimalNotation();

    if (decimal != '.') {
      s = s.replace('.', decimal);
    }

    builder.append(s);
  }
}
