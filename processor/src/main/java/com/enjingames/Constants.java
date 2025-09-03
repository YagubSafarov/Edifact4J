package com.enjingames;

import com.enjingames.edifact.annotations.EdifactElement;
import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.edifact.annotations.EdifactPreamble;
import com.enjingames.edifact.annotations.EdifactSegment;
import com.enjingames.edifact.annotations.EdifactSegmentGroup;
import java.lang.annotation.Annotation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.Set;

/**
 * Contains common constants used across the EDIFACT processing framework.
 * <p>
 * This includes sets of known Java classes, EDIFACT-related annotations,
 * configuration property keys, default values, and fixed paths used
 * for service provider interface (SPI) loading and code generation.
 * </p>
 */
public class Constants {

  /**
   * Private constructor to prevent instantiation.
   */
  private Constants() {
    // No initialization required
  }

  /**
   * A set of known Java classes that the framework recognizes and supports by default.
   * Includes common primitive wrapper classes and date/time classes.
   */
  public static final Set<Class<?>> KNOWN_CLASSES = Set.of(
      String.class,
      Integer.class,
      Byte.class,
      Short.class,
      Long.class,
      Character.class,
      Double.class,
      Float.class,
      Date.class,
      LocalDate.class,
      LocalTime.class,
      LocalDateTime.class
  );

  /**
   * A set of annotation classes related to the EDIFACT model.
   * These annotations mark messages, segments, segment groups, elements, and preambles.
   */
  public static final Set<Class<? extends Annotation>> EDIFACT_ANNOTATIONS = Set.of(
      EdifactMessage.class,
      EdifactPreamble.class,
      EdifactSegment.class,
      EdifactSegmentGroup.class,
      EdifactElement.class
  );

  /**
   * The key for the model type property used in configuration or annotation processing.
   */
  public static final String MODEL_TYPE = "modelType";

  /**
   * The key for the builder type property used in configuration or annotation processing.
   */
  public static final String BUILDER_TYPE = "builderType";

  /**
   * The default maximum depth used if no custom configuration is provided.
   */
  public static final int DEFAULT_MAX_DEPTH = 10;

  /**
   * Suffix appended to generated registry classes that manage EDIFACT builders.
   */
  public static final String REGISTRY_CLASS_SUFFIX = "EdifactBuilderRegistry";

  /**
   * The path to the service provider configuration file listing EDIFACT builder providers.
   */
  public static final String PROVIDER_SPI_PATH =
      "META-INF/services/com.enjingames.edifact.core.EdifactBuilderProvider";

  /**
   * The Java package where generated builder registry classes are placed.
   */
  public static final String BUILDER_REGISTRY_PACKAGE = "com.enjingames.edifact.generated";

  /**
   * The path to the service provider configuration file listing annotation processors.
   */
  public static final String PROCESSOR_SPI_PATH =
      "META-INF/services/javax.annotation.processing.Processor";

  /**
   * The fully qualified class name of the EDIFACT annotation processor.
   */
  public static final String PROCESSOR_CLASS =
      "com.enjingames.processors.EdifactProcessor";

  /**
   * The file path for the models map data file.
   */
  public static final String MODELS_DATA_FILE_PATH = "models_map.txt";
}
