package com.enjingames.generators;

/**
 * Interface for generating the Service Provider Interface (SPI) entry for annotation processors or
 * other code generation components.
 */
public interface SpiGenerator {

  /**
   * Generates the SPI file used by Java's ServiceLoader mechanism, typically written to
   * META-INF/services.
   */
  void generateProcessorSpi();
}
