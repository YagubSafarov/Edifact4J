package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;
import java.text.ParseException;

/**
 * Converter for EDIFACT elements representing Character values.
 * <p>
 * Handles deserialization from CharSequence to Character and serialization from Character to
 * EDIFACT output.
 * </p>
 */
public class CharacterConverter implements FieldConverter<Character> {

  /**
   * Default constructor for CharacterConverter.
   */
  public CharacterConverter() {
    // no-op
  }

  /**
   * Deserializes a Character value from the given EDIFACT element and character sequence.
   *
   * @param edifactElement the metadata of the EDIFACT element
   * @param charSequence   the character sequence containing the serialized character
   * @param context        the EDIFACT processing context
   * @return the first character of the sequence, or null if input is null or empty
   * @throws ParseException never thrown for Character conversion
   *     (compliant with FieldConverter interface)
   */
  @Override
  public Character deserialize(ElementInfo edifactElement, CharSequence charSequence,
                               EdifactContext context) throws ParseException {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }
    return charSequence.charAt(0);
  }

  /**
   * Serializes a Character value into the EDIFACT output.
   *
   * @param builder        the Appendable builder to write the serialized value to
   * @param edifactElement the metadata of the EDIFACT element
   * @param context        the EDIFACT processing context
   * @param value          the Character value to serialize; if null, nothing is appended
   * @throws IOException if writing to the builder fails
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Character value) throws IOException {
    if (value == null) {
      return;
    }
    builder.append(value);
  }
}
