package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;
import java.text.ParseException;

/**
 * Converter for EDIFACT elements representing Byte values.
 * <p>
 * Handles deserialization from CharSequence to Byte and serialization from Byte to CharSequence.
 * </p>
 */
public class ByteConverter implements FieldConverter<Byte> {

  /**
   * Default constructor for ByteConverter.
   */
  public ByteConverter() {
    // no-op
  }

  /**
   * Deserializes a Byte value from the given EDIFACT element and character sequence.
   *
   * @param edifactElement the metadata of the EDIFACT element
   * @param charSequence   the character sequence containing the serialized byte value
   * @param context        the EDIFACT processing context
   * @return the deserialized Byte value, or null if the input is null or empty
   * @throws ParseException never thrown for Byte conversion
   *     (compliant with FieldConverter interface)
   */
  @Override
  public Byte deserialize(ElementInfo edifactElement, CharSequence charSequence,
                          EdifactContext context) throws ParseException {
    if (charSequence == null || charSequence.isEmpty()) {
      return null;
    }
    return Byte.parseByte(charSequence.toString());
  }

  /**
   * Serializes a Byte value into the EDIFACT output.
   *
   * @param builder        the Appendable builder to write the serialized value to
   * @param edifactElement the metadata of the EDIFACT element
   * @param context        the EDIFACT processing context
   * @param value          the Byte value to serialize,
   *                       can be null (in which case nothing is appended)
   * @throws IOException if writing to the builder fails
   */
  @Override
  public void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context,
                        Byte value) throws IOException {
    if (value == null) {
      return;
    }
    builder.append(Byte.toString(value));
  }
}
