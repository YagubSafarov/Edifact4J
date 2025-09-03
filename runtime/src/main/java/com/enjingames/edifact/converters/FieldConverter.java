package com.enjingames.edifact.converters;

import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.ElementInfo;
import java.io.IOException;
import java.text.ParseException;

/**
 * Interface defining methods for converting between EDIFACT element textual representations and
 * Java objects of type {@code T}.
 *
 * @param <T> the type of the object this converter handles
 */
public interface FieldConverter<T> {

  /**
   * Deserializes a value of type {@code T} from the given character sequence, using the provided
   * EDIFACT element metadata and processing context.
   *
   * @param edifactElement metadata describing the EDIFACT element
   * @param charSequence   the textual representation of the value to deserialize
   * @param context        the EDIFACT context providing additional parameters
   * @return the deserialized value of type {@code T}, or null if input is empty or invalid
   * @throws ParseException if the input cannot be parsed into a value of type {@code T}
   */
  T deserialize(ElementInfo edifactElement, CharSequence charSequence, EdifactContext context)
      throws ParseException;

  /**
   * Serializes the given value of type {@code T} into its EDIFACT textual representation,
   * appending it to the provided {@link Appendable}.
   *
   * @param builder        the appendable to write the serialized output to
   * @param edifactElement metadata describing the EDIFACT element
   * @param context        the EDIFACT context providing additional parameters
   * @param value          the value to serialize; if null, nothing is appended
   * @throws IOException if writing to the appendable fails
   */
  void serialize(Appendable builder, ElementInfo edifactElement, EdifactContext context, T value)
      throws IOException;
}
