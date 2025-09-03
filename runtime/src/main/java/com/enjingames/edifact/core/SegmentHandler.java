package com.enjingames.edifact.core;

import java.text.ParseException;

/**
 * Interface defining methods for handling EDIFACT segments during parsing.
 */
public interface SegmentHandler {

  /**
   * Sets the preamble text that appears before the first EDIFACT segment.
   *
   * @param preamble the preamble text as a CharSequence
   */
  void setPreamble(CharSequence preamble);

  /**
   * Called before deserialization begins, to perform any necessary setup.
   */
  void preDeserialize();

  /**
   * Called after deserialization completes, to perform any necessary cleanup or finalization.
   */
  void postDeserialize();

  /**
   * Called for each segment encountered during parsing.
   *
   * @param segmentView the view representing the current segment
   * @param context     the EDIFACT parsing context
   * @param service     the EDIFACT service providing converters and configuration
   * @throws ParseException if the segment cannot be parsed correctly
   */
  void onSegment(SegmentView segmentView, EdifactContext context, EdifactService service)
      throws ParseException;

  /**
   * Returns the result object built by the handler after processing segments.
   *
   * @return the parsed result object
   */
  Object getResult();
}
