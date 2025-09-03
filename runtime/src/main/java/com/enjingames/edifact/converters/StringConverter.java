package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;

/**
 * Converter for handling string values during serialization and deserialization
 * in EDIFACT messages.
 */
public class StringConverter implements FieldConverter<String> {

  /**
   * Creates a new instance of {@code StringConverter}.
   */
  public StringConverter() {
    // No initialization required
  }

  /**
   * Serializes a string value into the given {@link Appendable} builder,
   * if the value is not null or empty.
   *
   * @param builder        the appendable object to write serialized data to
   * @param edifactElement metadata about the EDIFACT element
   * @param context        the serialization context
   * @param value          the string value to serialize
   * @throws IOException if an I/O error occurs during writing
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        String value) throws IOException {
    if (value != null && !value.isEmpty()) {
      builder.append(value);
    }
  }

  /**
   * Deserializes a string value from the given {@link CharSequence}.
   *
   * @param edifactElement metadata about the EDIFACT element
   * @param charSequence   the input character sequence to deserialize
   * @param context        the deserialization context
   * @return the string obtained from the charSequence, or {@code null} if input is null or empty
   */
  @Override
  public String deserialize(ElementInfo edifactElement, CharSequence charSequence,
                            EdifactContext context) {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }
    return charSequence.toString();
  }
}
