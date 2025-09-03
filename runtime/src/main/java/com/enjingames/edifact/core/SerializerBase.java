package com.enjingames.edifact.core;

import java.io.IOException;

/**
 * Generic interface for serializing objects of type T into EDIFACT format.
 *
 * @param <T> the type of the object to serialize
 */
public interface SerializerBase<T> {

  /**
   * Serializes the given data object into EDIFACT format and appends the result to the provided
   * {@link Appendable}.
   *
   * @param context        the EDIFACT context containing parameters and cache
   * @param edifactService the service providing field converters and serialization logic
   * @param builder        the Appendable to write the serialized output to
   * @param data           the data object to serialize
   * @throws IOException if an I/O error occurs while writing to the builder
   */
  void handle(EdifactContext context, EdifactService edifactService, Appendable builder, T data)
      throws IOException;
}
