package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Represents a value in a segment element. It can be either a simple string value or a composite
 * with multiple components.
 */
public class ValueBlob {

  private final String value;
  private final String[] componentValues;
  private final boolean component;

  /**
   * Constructs a ValueBlob for a simple (non-composite) element.
   *
   * @param value the element value
   */
  public ValueBlob(String value) {
    this.value = value;
    this.componentValues = null;
    this.component = false;
  }

  /**
   * Constructs a ValueBlob for a composite element with components.
   *
   * @param componentValues array of component values
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP2",
      justification = "Performance is critical, and the calling code does not modify the array")
  public ValueBlob(String[] componentValues) {
    this.value = null;
    this.componentValues = componentValues;
    this.component = true;  // Fix: set to true here to indicate composite value
  }

  /**
   * Returns the simple value. Null if this is a composite value.
   *
   * @return the string value or null
   */
  public String getValue() {
    return value;
  }

  /**
   * Returns the component values if this is a composite value. Null if this is a simple value.
   *
   * @return array of component values or null
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP",
      justification = "Performance critical, caller must not modify the array")
  public String[] getComponentValues() {
    return componentValues;
  }

  /**
   * Returns whether this ValueBlob is composite (has components).
   *
   * @return true if composite, false otherwise
   */
  public boolean isComponent() {
    return component;
  }
}
