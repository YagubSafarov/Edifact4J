package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Canonical constructor.
 *
 * @param <T> the type of the deserialized result object
 *
 * @param context the EDIFACT context containing parsing state and metadata
 * @param result the deserialized object of type T
 */
public record EdifactDeserializeResult<T>(EdifactContext context, T result) {

  /**
   * Canonical constructor for EdifactDeserializeResult.
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP2",
      justification = "EdifactContext is immutable or not modified after passing")
  public EdifactDeserializeResult {
    // canonical constructor body is empty
  }

  /**
   * Returns the EDIFACT context related to this deserialization.
   *
   * @return the EDIFACT context
   */
  @Override
  @SuppressFBWarnings(value = "EI_EXPOSE_REP",
      justification = "The context is intentionally exposed for modification by the caller")
  public EdifactContext context() {
    return context;
  }

  /**
   * Returns the deserialized object result.
   *
   * @return the deserialized object of type T
   */
  @Override
  public T result() {
    return result;
  }
}
