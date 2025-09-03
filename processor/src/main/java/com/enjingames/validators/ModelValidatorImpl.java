package com.enjingames.validators;

import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.utils.EdifactValidatorUtil;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;

/**
 * Implementation of {@link ModelValidator} that validates classes annotated with
 * {@link EdifactMessage}.
 */
public class ModelValidatorImpl implements ModelValidator {

  private final ProcessingEnvironment processingEnv;
  private final Messager messager;

  /**
   * Creates a new {@code ModelValidatorImpl} with the given processing environment.
   *
   * @param processingEnv the annotation processing environment
   */
  public ModelValidatorImpl(ProcessingEnvironment processingEnv) {
    this.processingEnv = processingEnv;
    this.messager = processingEnv.getMessager();
  }

  /**
   * Validates the given {@link TypeElement} annotated with {@link EdifactMessage}.
   * <p>
   * If the element is invalid, this method logs an error message to the compiler output
   * and returns {@code false}.
   * </p>
   *
   * @param typeElement the element to validate
   * @return {@code true} if validation passes; {@code false} otherwise
   */
  @Override
  public boolean validate(TypeElement typeElement) {
    boolean isValid = true;

    try {
      EdifactValidatorUtil.validateMessage(processingEnv, typeElement);
    } catch (IllegalStateException e) {
      messager.printMessage(Diagnostic.Kind.ERROR,
          "Validation exception. " + e.getMessage(),
          typeElement);

      isValid = false;
    }
    return isValid;
  }
}
