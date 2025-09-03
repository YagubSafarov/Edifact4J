package com.enjingames.edifact.core;

/**
 * Interface for serializing EDIFACT data into a string representation.
 */
public interface Serializer {

  /**
   * Handles the serialization process, appending the serialized data to the provided
   * {@link StringBuilder} using the specified EDIFACT parameters.
   *
   * @param parameters the EDIFACT parameters defining separators and formatting
   * @param builder    the StringBuilder to append the serialized output to
   */
  void handle(EdifactParameters parameters, StringBuilder builder);

}
