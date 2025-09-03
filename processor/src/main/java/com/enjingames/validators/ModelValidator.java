package com.enjingames.validators;

import javax.lang.model.element.TypeElement;

/**
 * Defines a contract for validators that perform checks on annotated model elements
 * during annotation processing.
 */
public interface ModelValidator {

  /**
   * Performs validation on the given root element.
   *
   * @param rootElement the {@link TypeElement} representing a class, interface, or enum
   *                    that should be validated
   * @return {@code true} if validation passes; {@code false} otherwise
   */
  boolean validate(TypeElement rootElement);
}
