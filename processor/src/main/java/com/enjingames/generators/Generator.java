package com.enjingames.generators;

import javax.lang.model.element.TypeElement;

/**
 * Represents a generic interface for code generators that process annotated {@link TypeElement}s
 * during annotation processing.
 * <p>
 * A {@code Generator} typically takes annotated model elements (e.g., classes or interfaces)
 * and produces additional source files, metadata, or other resources based on them.
 * </p>
 */
public interface Generator {

  /**
   * Handles generation logic for a single annotated element.
   *
   * @param typeElement the annotated element (typically a class or interface)
   */
  void handle(TypeElement typeElement);

  /**
   * Finalizes generation after all annotated elements have been processed.
   * <p>
   * This method is useful for writing aggregated files (e.g., registries or configuration
   * files) or performing cleanup tasks after processing multiple elements.
   * </p>
   */
  void complete();
}
