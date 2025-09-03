package com.enjingames.edifact.core;

import java.text.ParseException;

/**
 * Generic interface for a builder that processes EDIFACT segments and constructs a model object of
 * type R.
 *
 * @param <T> the type of the builder itself (for fluent APIs / self-typing)
 * @param <R> the type of the model object produced by this builder
 */
public interface Builder<T extends Builder<?, R>, R>  {

  /**
   * Handles a single EDIFACT segment. Typically, this method processes the segment data and
   * updates internal state.
   *
   * @param segmentView the segment to handle
   * @param context     the parsing context holding state and configuration
   * @param service     the EDIFACT service providing converters and helpers
   * @return true if the segment was fully handled and no further segments expected, false if more
   *         segments need to be processed by this builder
   * @throws ParseException if parsing of the segment fails
   */
  boolean handle(SegmentView segmentView, EdifactContext context, EdifactService service)
      throws ParseException;

  /**
   * Returns the index of the currently handled segment or -1 if none.
   *
   * @return current handled index
   */
  int getCurrentHandledIndex();

  /**
   * Returns the model object constructed by this builder. May return null if building is not yet
   * complete.
   *
   * @return the built result
   */
  R getBuildResult();

  /**
   * Resets the builder to its initial state, clearing any accumulated data or state.
   */
  void reset();

  /**
   * Finalizes the building process, performing any necessary cleanup or validation to ensure the
   * model object is ready for use.
   */
  void complete();

  /**
   * Creates a new instance of this builder, optionally with the given parent builder.
   *
   * @param parent the parent builder of the new instance; may be null
   * @return a new builder instance of type T
   */
  T newBuilderInstance(Builder<? extends Builder<?, ?>, ?> parent);
}
