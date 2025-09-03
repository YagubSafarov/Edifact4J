package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Represents metadata about an EDIFACT segment, including its structure and behavior.
 */
public class SegmentInfo {

  private final String name;
  private final int index;
  private final boolean group;
  private final boolean collection;
  private final boolean array;
  private final boolean requireCaching;
  private final SegmentElementInfo[] elements;

  /**
   * Constructs a new SegmentInfo instance.
   *
   * @param name           the segment name or tag
   * @param index          the position index of the segment in the schema
   * @param group          whether this segment is a group (composed of sub-segments)
   * @param requireCaching whether segment data should be cached during parsing
   * @param collection     whether this segment represents a collection
   * @param array          whether this segment represents an array
   * @param elements       array of segment elements metadata
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP2",
      justification = "Performance is critical, and the calling code does not modify the array")
  public SegmentInfo(String name, int index, boolean group, boolean requireCaching,
                     boolean collection, boolean array, SegmentElementInfo[] elements) {
    this.name = name;
    this.index = index;
    this.group = group;
    this.collection = collection;
    this.array = array;
    this.requireCaching = requireCaching;
    this.elements = elements;
  }

  /**
   * Returns the segment name or tag.
   *
   * @return the segment name or tag
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the segment index in the schema.
   *
   * @return the segment index
   */
  public int getIndex() {
    return index;
  }

  /**
   * Returns true if this segment is a group segment (contains sub-segments).
   *
   * @return true if this segment is a group, false otherwise
   */
  public boolean isGroup() {
    return group;
  }

  /**
   * Returns true if this segment represents a collection.
   *
   * @return true if this segment is a collection, false otherwise
   */
  public boolean isCollection() {
    return collection;
  }

  /**
   * Returns true if this segment represents an array.
   *
   * @return true if this segment is an array, false otherwise
   */
  public boolean isArray() {
    return array;
  }

  /**
   * Returns true if this segment represents either a collection or an array.
   *
   * @return true if this segment is a collection or an array, false otherwise
   */
  public boolean isCollectionOrArray() {
    return collection || array;
  }

  /**
   * Returns true if this segment requires caching during parsing.
   *
   * @return true if caching is required, false otherwise
   */
  public boolean isRequireCaching() {
    return requireCaching;
  }

  /**
   * Returns the array of elements that compose this segment.
   *
   * @return an array of SegmentElementInfo objects representing the segment elements
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP",
      justification = "Performance critical, caller must not modify the array")
  public SegmentElementInfo[] getElements() {
    return elements;
  }
}
