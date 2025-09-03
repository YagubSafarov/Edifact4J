package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Map;

/**
 * Base implementation of the {@link Schema} interface that provides lazy initialization and
 * matching logic for EDIFACT segment schemas.
 */
public abstract class SchemaBase implements Schema {

  /**
   * Creates a new instance of {@code SchemaBase}.
   */
  protected SchemaBase() {
    // No initialization required
  }

  /**
   * A map of segment name hashes to lists of their positions (indexes).
   * Used for fast lookup during parsing.
   */
  protected Map<Integer, List<Integer>> indexMap;

  /**
   * A list of segment metadata for the schema.
   */
  protected List<SegmentInfo> segmentInfoList;

  private boolean indexesBuilt = false;
  private boolean segmentElementsBuilt = false;

  // Lazily build index map
  private void callBuildIndexes() {
    indexMap = buildIndexes();
    indexesBuilt = true;
  }

  // Lazily build full segment element structure
  private void callBuildSegmentElements() {
    segmentInfoList = buildSegmentElements();
    segmentElementsBuilt = true;
  }

  private Map<Integer, List<Integer>> getIndexMap() {
    if (!indexesBuilt) {
      callBuildIndexes();
    }
    return indexMap;
  }

  /**
   * Subclasses must implement this method to populate {@link #indexMap}.
   *
   * @return a map where each key is the hash of a segment name and each value
   *         is a list of positions (indexes) where that segment appears in the schema.
   */
  protected abstract Map<Integer, List<Integer>> buildIndexes();

  /**
   * Subclasses must implement this method to populate {@link #segmentInfoList}.
   *
   * @return a list of {@link SegmentInfo} describing the segments in this schema.
   */
  protected abstract List<SegmentInfo> buildSegmentElements();

  /**
   * Returns the list of segment metadata, building it if needed.
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP",
      justification = "SegmentInfoList is intentionally modifiable by caller")
  @Override
  public List<SegmentInfo> getSegmentInfoList() {
    if (!segmentElementsBuilt) {
      callBuildSegmentElements();
    }
    return segmentInfoList;
  }

  /**
   * Performs a binary search on the prebuilt index map to find the next position of a segment
   * with the given hash after the specified index.
   *
   * @param hash       the hash of the segment name
   * @param startIndex the index to start searching from
   * @return the index of the next matching segment, or -1 if none found
   */
  @Override
  public int findNextMatchIndexed(Integer hash, int startIndex) {
    List<Integer> positions = getIndexMap().get(hash);
    if (positions == null || positions.isEmpty()) {
      return -1;
    }

    int left = 0;
    int right = positions.size() - 1;
    while (left <= right) {
      int mid = (left + right) >>> 1;
      if (positions.get(mid) < startIndex) {
        left = mid + 1;
      } else {
        right = mid - 1;
      }
    }

    return (left < positions.size()) ? positions.get(left) : -1;
  }
}
