package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Represents detailed information about a segment element in an EDIFACT message. Extends
 * ElementInfo to include whether the element is a composite component and holds child elements if
 * it is.
 */
public class SegmentElementInfo extends ElementInfo {

  // Indicates if this element is a composite component (i.e., has sub-elements)
  private final boolean component;

  // Array of child ElementInfo objects if this element is a component; otherwise empty or null
  private final ElementInfo[] children;

  /**
   * Constructs a SegmentElementInfo.
   *
   * @param name      the name of the element
   * @param format    the format string (e.g., date pattern)
   * @param position  the position of the element in the segment
   * @param component true if this element is a composite component, false if simple
   * @param children  the array of child elements if composite; null or empty if simple element
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP2",
      justification = "Performance is critical, and the calling code does not modify the array")
  public SegmentElementInfo(String name, String format, int position, boolean component,
                            ElementInfo[] children) {
    super(name, format, position);
    this.component = component;
    this.children = children;
  }

  /**
   * Returns true if this element is a composite component (has child elements).
   *
   * @return true if this element is a composite component, false otherwise
   */
  public boolean isComponent() {
    return component;
  }

  /**
   * Returns the child elements of this component element.
   *
   * @return an array of child ElementInfo objects if this is a composite component;
   *         null or empty array if it is a simple element
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP",
      justification = "Performance critical, caller must not modify the array")
  public ElementInfo[] getChildren() {
    return children;
  }
}
