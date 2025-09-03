package com.enjingames.edifact.core;

/**
 * Represents a view of a parsed EDIFACT segment, providing access to its tag, elements, and
 * components without copying data.
 * <p>
 * This class holds internal buffers and indexes to efficiently access parts of the segment.
 * </p>
 */
public class SegmentView {

  private static final int MAX_ELEMENTS = 1000;
  private static final int MAX_COMPONENTS = 100;

  /**
   * Character buffer containing the raw segment data.
   */
  final char[] buffer;

  /**
   * Start index of the segment tag in the buffer.
   */
  int tagStart;
  /**
   * Length of the segment tag.
   */
  int tagLength;
  /**
   * Number of data elements in the segment.
   */
  int elementCount;

  /**
   * Start indices of elements within the buffer.
   */
  int[] elementStart = new int[MAX_ELEMENTS];
  /**
   * Lengths of elements within the buffer.
   */
  int[] elementLength = new int[MAX_ELEMENTS];

  /**
   * Start indices of components within each element.
   */
  int[][] componentStart = new int[MAX_ELEMENTS][MAX_COMPONENTS];
  /**
   * Lengths of components within each element.
   */
  int[][] componentLength = new int[MAX_ELEMENTS][MAX_COMPONENTS];

  /**
   * Number of components in each element.
   */
  int[] componentCount = new int[MAX_ELEMENTS];

  /**
   * Constructs a SegmentView with a given buffer size.
   *
   * @param bufferSize the size of the internal char buffer to hold segment data
   */
  public SegmentView(int bufferSize) {
    this.buffer = new char[bufferSize];
  }

  /**
   * Returns the segment tag as a CharSequence. The tag is the identifier at the start of the
   * segment.
   *
   * @return the segment tag
   */
  public CharSequence getTag() {
    return new CharArrayCharSequence(buffer, tagStart, tagLength);
  }

  /**
   * Checks if the element at the specified index has multiple components.
   *
   * @param elementIndex the index of the element
   * @return true if the element contains more than one component, false otherwise
   * @throws IndexOutOfBoundsException if elementIndex is invalid
   */
  public boolean isComponent(int elementIndex) {
    return componentCount[elementIndex] > 1;
  }

  /**
   * Returns the data element at the specified index as a CharSequence.
   *
   * @param index the element index
   * @return the element data
   * @throws IndexOutOfBoundsException if index is out of range
   */
  public CharSequence getElement(int index) {
    if (index >= elementCount) {
      throw new IndexOutOfBoundsException();
    }
    return new CharArrayCharSequence(buffer, elementStart[index], elementLength[index]);
  }

  /**
   * Returns the number of elements in this segment.
   *
   * @return the element count
   */
  public int getElementCount() {
    return elementCount;
  }

  /**
   * Returns the component at the specified element and component indices.
   *
   * @param elementIndex   the index of the element
   * @param componentIndex the index of the component within the element
   * @return the component data as a CharSequence
   * @throws IndexOutOfBoundsException if elementIndex or componentIndex is invalid
   */
  public CharSequence getComponent(int elementIndex, int componentIndex) {
    if (elementIndex >= elementCount) {
      throw new IndexOutOfBoundsException();
    }
    if (componentIndex >= componentCount[elementIndex]) {
      throw new IndexOutOfBoundsException();
    }
    return new CharArrayCharSequence(
        buffer,
        componentStart[elementIndex][componentIndex],
        componentLength[elementIndex][componentIndex]
    );
  }

  /**
   * Returns the number of components within a specified element.
   *
   * @param elementIndex the index of the element
   * @return the number of components in the element
   * @throws IndexOutOfBoundsException if elementIndex is invalid
   */
  public int getComponentElementCount(int elementIndex) {
    if (elementIndex >= elementCount) {
      throw new IndexOutOfBoundsException();
    }
    return componentCount[elementIndex];
  }
}
