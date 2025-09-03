package com.enjingames.edifact.core;

/**
 * Represents metadata information about an EDIFACT element.
 * This class holds the name, format, and position of the element within a segment or composite
 * structure.
 */
public class ElementInfo {

  /**
   * The name or identifier of the element.
   */
  private final String name;

  /**
   * The format pattern (e.g., date/time format) of the element.
   */
  private final String format;

  /**
   * The zero-based position of the element in the segment.
   */
  private final int position;

  /**
   * Constructs an {@code ElementInfo} with the given name, format, and position.
   *
   * @param name     the name or identifier of the element
   * @param format   the format string for parsing/formatting the element
   * @param position the position index of the element in its parent structure
   */
  public ElementInfo(String name, String format, int position) {
    this.name = name;
    this.format = format;
    this.position = position;
  }

  /**
   * Returns the name of the element.
   *
   * @return the name of the element
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the format string of the element.
   *
   * @return the format string of the element
   */
  public String getFormat() {
    return format;
  }

  /**
   * Returns the position index of the element.
   *
   * @return the position index of the element
   */
  public int getPosition() {
    return position;
  }
}
