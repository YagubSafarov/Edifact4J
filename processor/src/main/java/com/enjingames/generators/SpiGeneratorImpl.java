package com.enjingames.generators;

import com.enjingames.Constants;
import java.io.IOException;
import java.io.Writer;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.tools.Diagnostic;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

/**
 * Implementation of the SPI file generator for the annotation processor.
 */
public class SpiGeneratorImpl implements SpiGenerator {

  private final Filer filer;
  private final Messager messager;

  private boolean processorSpiGenerated = false;

  /**
   * Constructs a SPI generator implementation.
   *
   * @param filer    the Filer used to create new files and resources
   * @param messager the Messager used to report messages, warnings, and errors
   */
  public SpiGeneratorImpl(Filer filer, Messager messager) {
    this.filer = filer;
    this.messager = messager;
  }

  /**
   * Generates the SPI file if it has not been generated yet. Writes the processor class name into
   * the META-INF/services resource.
   */
  @Override
  public void generateProcessorSpi() {
    if (processorSpiGenerated) {
      return;
    }
    try {
      // Create the resource with the path from constants
      FileObject serviceFile = filer.createResource(
          StandardLocation.CLASS_OUTPUT,
          "",
          Constants.PROCESSOR_SPI_PATH
      );

      try (Writer writer = serviceFile.openWriter()) {
        writer.write(Constants.PROCESSOR_CLASS);
        writer.write(
            System.lineSeparator()); // use system line separator for cross-platform compatibility
      }

      messager.printMessage(Diagnostic.Kind.NOTE,
          "Successfully generated SPI for " + Constants.PROCESSOR_CLASS);
      processorSpiGenerated = true;
    } catch (IOException e) {
      messager.printMessage(Diagnostic.Kind.ERROR,
          "Failed to generate SPI for " + Constants.PROCESSOR_CLASS + ": " + e.getMessage());
    }
  }
}
