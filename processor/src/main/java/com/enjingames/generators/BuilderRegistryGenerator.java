package com.enjingames.generators;

import java.util.List;
import java.util.Map;

/**
 * Interface for generating a builder registry that maps model types to their corresponding builder
 * types.
 */
public interface BuilderRegistryGenerator {

  /**
   * Generates the builder registry based on the given model-to-builder mappings.
   *
   * @param modelMappings a list of mappings where each map contains keys such as "modelType" and
   *                      "builderType" with their corresponding fully qualified class names
   */
  void generateBuilderRegistry(List<Map<String, String>> modelMappings);
}
