package com.enjingames.edifact.core;

/**
 * Builder class for constructing {@link EdifactParameters} with customizable EDIFACT separators and
 * symbols.
 * Provides default EDIFACT separators and allows overriding via fluent "with" methods.
 */
public class EdifactParameterBuilder {

  private char componentDataElementSeparator;
  private char dataElementSeparator;
  private char decimalNotation;
  private char releaseIndicator;
  private char reservedSymbol;
  private char segmentTerminator;

  /**
   * Private constructor initializing default EDIFACT separators and symbols.
   */
  private EdifactParameterBuilder() {
    this.componentDataElementSeparator = ':';
    this.dataElementSeparator = '+';
    this.decimalNotation = '.';
    this.releaseIndicator = '?';
    this.reservedSymbol = ' ';
    this.segmentTerminator = '\'';
  }

  /**
   * Creates a new builder instance with default EDIFACT parameters.
   *
   * @return a new instance of {@code EdifactParameterBuilder}
   */
  public static EdifactParameterBuilder create() {
    return new EdifactParameterBuilder();
  }

  /**
   * Builds the {@link EdifactParameters} instance with the configured parameters.
   *
   * @return the constructed {@code EdifactParameters} instance
   */
  public EdifactParameters build() {
    return new EdifactParameters(componentDataElementSeparator,
        dataElementSeparator,
        decimalNotation,
        releaseIndicator,
        reservedSymbol,
        segmentTerminator);
  }

  /**
   * Sets the component data element separator character.
   *
   * @param componentDataElementSeparator the separator character to set
   * @return this builder instance for chaining
   */
  public EdifactParameterBuilder withComponentDataElementSeparator(
      char componentDataElementSeparator) {
    this.componentDataElementSeparator = componentDataElementSeparator;
    return this;
  }

  /**
   * Sets the data element separator character.
   *
   * @param dataElementSeparator the separator character to set
   * @return this builder instance for chaining
   */
  public EdifactParameterBuilder withDataElementSeparator(char dataElementSeparator) {
    this.dataElementSeparator = dataElementSeparator;
    return this;
  }

  /**
   * Sets the decimal notation character.
   *
   * @param decimalNotation the decimal character to set
   * @return this builder instance for chaining
   */
  public EdifactParameterBuilder withDecimalNotation(char decimalNotation) {
    this.decimalNotation = decimalNotation;
    return this;
  }

  /**
   * Sets the release indicator character.
   *
   * @param releaseIndicator the release indicator character to set
   * @return this builder instance for chaining
   */
  public EdifactParameterBuilder withReleaseIndicator(char releaseIndicator) {
    this.releaseIndicator = releaseIndicator;
    return this;
  }

  /**
   * Sets the reserved symbol character.
   *
   * @param reservedSymbol the reserved symbol character to set
   * @return this builder instance for chaining
   */
  public EdifactParameterBuilder withReservedSymbol(char reservedSymbol) {
    this.reservedSymbol = reservedSymbol;
    return this;
  }

  /**
   * Sets the segment terminator character.
   *
   * @param segmentTerminator the segment terminator character to set
   * @return this builder instance for chaining
   */
  public EdifactParameterBuilder withSegmentTerminator(char segmentTerminator) {
    this.segmentTerminator = segmentTerminator;
    return this;
  }
}
