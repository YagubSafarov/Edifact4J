package com.enjingames.edifact.core;

/**
 * Immutable configuration class for EDIFACT syntax parameters.
 * Defines the characters used to separate elements, indicate release, and terminate segments in an
 * EDIFACT message.
 */
public class EdifactParameters {

  private final char componentDataElementSeparator;
  private final char dataElementSeparator;
  private final char decimalNotation;
  private final char releaseIndicator;
  private final char reservedSymbol;
  private final char segmentTerminator;

  /**
   * Constructs an instance with the default EDIFACT syntax characters.
   *
   * <ul>
   *     <li>Component data element separator: {@code ':'}</li>
   *     <li>Data element separator: {@code '+'}</li>
   *     <li>Decimal notation: {@code '.'}</li>
   *     <li>Release indicator: {@code '?'}</li>
   *     <li>Reserved symbol: {@code ' '}</li>
   *     <li>Segment terminator: {@code '\''}</li>
   * </ul>
   */
  public EdifactParameters() {
    this.componentDataElementSeparator = ':';
    this.dataElementSeparator = '+';
    this.decimalNotation = '.';
    this.releaseIndicator = '?';
    this.reservedSymbol = ' ';
    this.segmentTerminator = '\'';
  }

  /**
   * Constructs an instance with custom EDIFACT syntax characters.
   *
   * @param componentDataElementSeparator character used to separate components within a data
   *                                      element
   * @param dataElementSeparator          character used to separate data elements
   * @param decimalNotation               character used for decimal points
   * @param releaseIndicator              character used to escape separator characters
   * @param reservedSymbol                reserved character (often unused)
   * @param segmentTerminator             character used to terminate a segment
   */
  public EdifactParameters(char componentDataElementSeparator, char dataElementSeparator,
                           char decimalNotation,
                           char releaseIndicator, char reservedSymbol, char segmentTerminator) {
    this.componentDataElementSeparator = componentDataElementSeparator;
    this.dataElementSeparator = dataElementSeparator;
    this.decimalNotation = decimalNotation;
    this.releaseIndicator = releaseIndicator;
    this.reservedSymbol = reservedSymbol;
    this.segmentTerminator = segmentTerminator;
  }

  /**
   * Returns the component data element separator.
   *
   * @return the component data element separator
   */
  public char getComponentDataElementSeparator() {
    return componentDataElementSeparator;
  }

  /**
   * Returns the data element separator.
   *
   * @return the data element separator
   */
  public char getDataElementSeparator() {
    return dataElementSeparator;
  }

  /**
   * Returns the decimal notation character.
   *
   * @return the decimal notation character
   */
  public char getDecimalNotation() {
    return decimalNotation;
  }

  /**
   * Returns the release indicator character.
   *
   * @return the release indicator character
   */
  public char getReleaseIndicator() {
    return releaseIndicator;
  }

  /**
   * Returns the reserved symbol character.
   *
   * @return the reserved symbol character
   */
  public char getReservedSymbol() {
    return reservedSymbol;
  }

  /**
   * Returns the segment terminator character.
   *
   * @return the segment terminator character
   */
  public char getSegmentTerminator() {
    return segmentTerminator;
  }

  /**
   * Checks if all parameters match the EDIFACT default syntax characters.
   *
   * @return {@code true} if all parameters are default; {@code false} otherwise
   */
  public boolean isDefault() {
    return componentDataElementSeparator == ':'
        && dataElementSeparator == '+'
        && decimalNotation == '.'
        && releaseIndicator == '?'
        && reservedSymbol == ' '
        && segmentTerminator == '\'';
  }
}
