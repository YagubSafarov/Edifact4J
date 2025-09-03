package com.enjingames.edifact.core;

import java.util.List;

/**
 * Represents a schema definition for an EDIFACT group or message.
 * <p>
 * The schema contains information about the expected segments and their matching rules.
 * </p>
 */
public interface Schema {

  /**
   * Finds the index of the next segment definition that matches the given hash, starting from the
   * specified index. This method assumes the segment list is indexed.
   *
   * @param hash       the hash of the segment name to match
   * @param startIndex the index to start the search from
   * @return the index of the matching segment, or -1 if not found
   */
  int findNextMatchIndexed(Integer hash, int startIndex);

  /**
   * Returns the list of {@link SegmentInfo} objects that define the segments expected in this
   * schema.
   *
   * @return a list of {@code SegmentInfo}
   */
  List<SegmentInfo> getSegmentInfoList();
}
