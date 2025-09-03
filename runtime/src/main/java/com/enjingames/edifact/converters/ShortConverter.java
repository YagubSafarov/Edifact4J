package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;

/**
 * Converter implementation for {@link Short} type.
 * Provides methods to serialize and deserialize Short values according to EDIFACT conventions.
 */
public class ShortConverter implements FieldConverter<Short> {

  /**
   * Creates a new {@code ShortConverter} instance.
   */
  public ShortConverter() {
    // No initialization required
  }

  /**
   * Deserializes a Short value from the given character sequence.
   *
   * @param edifactElement metadata describing the EDIFACT element
   * @param charSequence   the textual representation of the value
   * @param context        the EDIFACT context providing parameters
   * @return the parsed Short value, or null if the input is null or empty
   */
  @Override
  public Short deserialize(ElementInfo edifactElement, CharSequence charSequence,
                           EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }
    return Short.parseShort(charSequence.toString());
  }

  /**
   * Serializes the given Short value into its string representation.
   *
   * @param builder        the Appendable to append the serialized value to
   * @param edifactElement metadata describing the EDIFACT element
   * @param context        the EDIFACT context providing parameters
   * @param value          the Short value to serialize; if null, nothing is appended
   * @throws IOException if an I/O error occurs while appending
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Short value) throws IOException {
    if (value == null) {
      return;
    }
    builder.append(Short.toString(value));
  }
}
