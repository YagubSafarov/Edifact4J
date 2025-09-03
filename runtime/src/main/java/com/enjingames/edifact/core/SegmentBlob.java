package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Represents a parsed EDIFACT segment in a simplified "blob" structure, storing its tag and
 * associated element/component values.
 */
public class SegmentBlob {

  // The segment tag (e.g., "UNH", "BGM", etc.)
  private final String tag;

  // The values of the segment (elements and components), wrapped in ValueBlob
  private final ValueBlob[] values;

  /**
   * Constructs a SegmentBlob from a SegmentView, extracting all element/component data.
   *
   * @param segmentView the parsed view of the segment
   */
  public SegmentBlob(SegmentView segmentView) {
    tag = segmentView.getTag().toString();
    values = new ValueBlob[segmentView.elementCount];

    for (int i = 0; i < segmentView.elementCount; i++) {

      // If this element is a composite (has multiple components)
      if (segmentView.isComponent(i)) {

        String[] componentValues = new String[segmentView.componentCount[i]];

        for (int j = 0; j < segmentView.componentCount[i]; j++) {
          componentValues[j] = segmentView.getComponent(i, j).toString();
        }

        // Store as a composite value
        values[i] = new ValueBlob(componentValues);

      } else {
        // Store as a single value
        values[i] = new ValueBlob(segmentView.getElement(i).toString());
      }
    }
  }

  /**
   * Returns the segment tag.
   *
   * @return the segment tag as a String
   */
  public String getTag() {
    return tag;
  }

  /**
   * Returns the array of values in the segment.
   *
   * @return an array of ValueBlob representing the elements/components of the segment
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP",
      justification = "Performance critical, caller must not modify the array")
  public ValueBlob[] getValues() {
    return values;
  }
}
