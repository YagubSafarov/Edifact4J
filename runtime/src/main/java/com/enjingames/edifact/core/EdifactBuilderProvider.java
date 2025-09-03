package com.enjingames.edifact.core;

import java.util.Map;

/**
 * Provides mappings from model classes to their corresponding segment handlers and serializers.
 * Implementations supply builders and serializers for EDIFACT message segments, allowing the
 * framework to construct and serialize segment data dynamically.
 */
public interface EdifactBuilderProvider {

  /**
   * Returns a map associating model classes with their corresponding segment handlers.
   *
   * @return a map where keys are model classes and values are SegmentHandler instances
   */
  Map<Class<?>, SegmentHandler> getBuilderMappings();

  /**
   * Returns a map associating model classes with their corresponding serializers.
   *
   * @return a map where keys are model classes and values are SerializerBase instances
   */
  Map<Class<?>, SerializerBase<?>> getSerializers();
}
