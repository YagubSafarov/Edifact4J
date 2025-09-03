package com.enjingames.utils;

import com.enjingames.Constants;
import com.enjingames.edifact.annotations.EdifactElement;
import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.edifact.annotations.EdifactPreamble;
import com.enjingames.edifact.annotations.EdifactSegment;
import com.enjingames.edifact.annotations.EdifactSegmentGroup;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;
import javax.tools.Diagnostic.Kind;

/**
 * Utility class for validating EDIFACT annotated classes during annotation processing. Ensures
 * proper annotation usage and field type consistency for messages, segments, groups, and
 * components.
 */
public class EdifactValidatorUtil {

  /**
   * Private constructor to prevent instantiation.
   */
  private EdifactValidatorUtil() {
    // No initialization required
  }

  /**
   * Validates an EDIFACT message class. Checks fields for correct annotations, types, and
   * structure.
   *
   * @param processingEnv the annotation processing environment
   * @param clazz         the message class element to validate
   * @throws IllegalStateException if validation fails
   */
  public static void validateMessage(ProcessingEnvironment processingEnv, TypeElement clazz) {
    Elements elements = processingEnv.getElementUtils();
    Types types = processingEnv.getTypeUtils();
    boolean hasValidSegmentOrGroup = false;

    validateConstructors(processingEnv, clazz);
    processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
        "Validating message: " + clazz.getQualifiedName());

    // Iterate through all fields of the message class
    for (Element field : elements.getAllMembers(clazz)) {
      if (field.getKind() != ElementKind.FIELD) {
        continue;
      }

      processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
          "Processing field '" + field.getSimpleName() + "' in class '"
              + clazz.getQualifiedName()
              + "' with type: " + field.asType());

      if (field.getAnnotation(EdifactPreamble.class) != null) {
        validatePreambleField(elements, types, clazz, field);
        continue;
      }

      if (field.getAnnotation(EdifactMessage.class) != null
          || field.getAnnotation(EdifactElement.class) != null) {
        throw new IllegalStateException(
            "Field '" + field.getSimpleName() + "' in class '" + clazz.getQualifiedName()
                + "' must not be annotated with @EdifactMessage or @EdifactElement");
      }

      hasValidSegmentOrGroup = true;
      validateFieldByType(processingEnv, elements, types, clazz, field);
    }

    if (!hasValidSegmentOrGroup) {
      throw new IllegalStateException("Class '" + clazz.getQualifiedName()
          + "' annotated as a message must have at least one field annotated with "
          + "@EdifactSegment or @EdifactSegmentGroup");
    }
  }

  /**
   * Validates a field annotated with @EdifactPreamble. Ensures the field is of type String.
   *
   * @param elements      utility for accessing elements
   * @param types         utility for type operations
   * @param clazz         the class containing the field
   * @param field         the field to validate
   * @throws IllegalStateException if the field type is not String
   */
  private static void validatePreambleField(Elements elements, Types types,
                                            TypeElement clazz, Element field) {
    TypeMirror fieldType = field.asType();
    if (!types.isSameType(fieldType, elements.getTypeElement("java.lang.String").asType())) {
      throw new IllegalStateException(
          "Field '" + field.getSimpleName() + "' in class '" + clazz.getQualifiedName()
              + "' annotated with @EdifactPreamble must be of type String");
    }
  }

  /**
   * Validates a field based on its type (array, collection, or other).
   *
   * @param processingEnv the annotation processing environment
   * @param elements      utility for accessing elements
   * @param types         utility for type operations
   * @param clazz         the class containing the field
   * @param field         the field to validate
   */
  private static void validateFieldByType(ProcessingEnvironment processingEnv, Elements elements,
                                          Types types,
                                          TypeElement clazz, Element field) {
    TypeMirror fieldType = field.asType();

    // Handle array types
    if (fieldType instanceof ArrayType arrayType) {
      validateArrayField(processingEnv, types, clazz, field, arrayType);
      return;
    }

    // Handle collection types
    if (fieldType instanceof DeclaredType declaredType) {
      validateDeclaredTypeField(processingEnv, elements, types, clazz, field, declaredType);
      return;
    }

    // Handle unsupported types
    processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
        "Field '" + field.getSimpleName() + "' in class '" + clazz.getQualifiedName()
            + "' has unsupported type: " + fieldType);
  }

  /**
   * Validates an array field. Ensures the array's component type is annotated with
   *
   * @param processingEnv the annotation processing environment
   * @param types         utility for type operations
   * @param clazz         the class containing the field
   * @param field         the array field to validate
   * @param arrayType     the array type
   *                     EdifactSegment or EdifactSegmentGroup.
   */
  private static void validateArrayField(ProcessingEnvironment processingEnv,
                                         Types types,
                                         TypeElement clazz, Element field, ArrayType arrayType) {
    if (field.getAnnotation(EdifactSegmentGroup.class) == null) {
      processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
          "Array field '" + field.getSimpleName() + "' in class '" + clazz.getQualifiedName()
              +
              "' must be annotated with @EdifactSegmentGroup");
      return;
    }

    TypeMirror componentType = arrayType.getComponentType();
    TypeElement componentTypeElement = (TypeElement) types.asElement(componentType);
    if (componentTypeElement != null) {
      processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
          "Validating array field '" + field.getSimpleName() + "' with component type: "
              + componentTypeElement.getQualifiedName());
      if (field.getAnnotation(EdifactSegmentGroup.class) != null) {
        validateGroup(processingEnv, componentTypeElement);
      } else {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
            "Array field '" + field.getSimpleName() + "' in class '"
                + clazz.getQualifiedName()
                + "' must be annotated with @EdifactSegmentGroup");
      }
    } else {
      processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
          "Cannot determine component type for array field '" + field.getSimpleName()
              + "' in class '" + clazz.getQualifiedName() + "'");
    }
  }

  /**
   * Validates a field of a declared type (e.g., Collection). Ensures the collection's element
   * type is annotated with &#064;EdifactSegment or &#064;EdifactSegmentGroup.
   *
   * @param processingEnv the annotation processing environment
   * @param elements      utility for accessing elements
   * @param types         utility for type operations
   * @param clazz         the class containing the field
   * @param field         the field to validate
   * @param declaredType  the declared type of the field
   */
  private static void validateDeclaredTypeField(ProcessingEnvironment processingEnv,
                                                Elements elements, Types types,
                                                TypeElement clazz, Element field,
                                                DeclaredType declaredType) {

    TypeElement typeElement = (TypeElement) types.asElement(declaredType);

    if (isCollectionType(processingEnv, typeElement, elements)) {
      if (field.getAnnotation(EdifactSegmentGroup.class) == null) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
            "Collection field '" + field.getSimpleName() + "' in class '"
                + clazz.getQualifiedName()
                + "' must be annotated with @EdifactSegmentGroup");
        return;
      }

      List<? extends TypeMirror> typeArguments = declaredType.getTypeArguments();

      if (!typeArguments.isEmpty()) {
        TypeMirror elementType = typeArguments.getFirst();
        TypeElement elementTypeElement = (TypeElement) types.asElement(elementType);
        if (elementTypeElement != null) {
          processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
              "Validating collection field '" + field.getSimpleName()
                  + "' with element type: " + elementTypeElement.getQualifiedName());
          if (field.getAnnotation(EdifactSegmentGroup.class) != null) {
            validateGroup(processingEnv, elementTypeElement);
          } else {
            processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
                "Collection field '" + field.getSimpleName() + "' in class '"
                    + clazz.getQualifiedName()
                    + "' must be annotated with @EdifactSegmentGroup");
          }
        } else {
          processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
              "Cannot determine element type for collection field '"
                  + field.getSimpleName() + "' in class '" + clazz.getQualifiedName()
                  + "'");
        }
      } else {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
            "Collection field '" + field.getSimpleName() + "' in class '"
                + clazz.getQualifiedName() + "' has no type arguments");
      }
    } else if (field.getAnnotation(EdifactSegment.class) != null) {
      validateSegment(processingEnv, typeElement);
    } else if (field.getAnnotation(EdifactSegmentGroup.class) != null) {
      validateGroup(processingEnv, typeElement);
    }
  }

  /**
   * Validates an EDIFACT segment class. Ensures fields comply with annotation and type rules for
   * segments.
   *
   * @param processingEnv the annotation processing environment
   * @param clazz         the segment class element to validate
   */
  public static void validateSegment(ProcessingEnvironment processingEnv, TypeElement clazz) {

    validateConstructors(processingEnv, clazz);
    Elements elements = processingEnv.getElementUtils();
    Types types = processingEnv.getTypeUtils();

    // Iterate through fields to validate segment structure
    for (Element field : elements.getAllMembers(clazz)) {
      if (field.getKind() != ElementKind.FIELD) {
        continue;
      }

      if (ClassUtil.notContainEdifactAnnotation(field)) {
        continue;
      }

      TypeMirror fieldType = field.asType();
      boolean isPrimitiveOrKnownType = fieldType.getKind().isPrimitive()
          || Constants.KNOWN_CLASSES.stream()
          .map(className -> elements.getTypeElement(className.getName()))
          .filter(Objects::nonNull)
          .map(TypeElement::asType)
          .anyMatch(knownType -> types.isSameType(fieldType, knownType));

      if (isPrimitiveOrKnownType) {
        continue;
      }

      TypeElement fieldTypeElement = (TypeElement) types.asElement(fieldType);
      if (!isComponent(fieldTypeElement, elements)) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
            "Field '" + field.getSimpleName() + "' in class '" + clazz.getQualifiedName()
                + "' annotated with @EdifactElement must be primitive or "
                + "a component class (with at least one @EdifactElement)");
      } else {
        validateComponent(processingEnv, fieldTypeElement);
      }
    }

    validatePositions(processingEnv, clazz);
  }

  /**
   * Validates an EDIFACT component class. Checks that the class has at least one field annotated
   * with @EdifactElement and no invalid annotations.
   *
   * @param processingEnv the annotation processing environment
   * @param clazz         the component class element to validate
   * @throws IllegalStateException if validation fails
   */
  public static void validateComponent(ProcessingEnvironment processingEnv, TypeElement clazz) {
    Elements elements = processingEnv.getElementUtils();
    boolean hasEdifactElement = false;

    // Iterate through fields to validate component structure
    for (Element field : elements.getAllMembers(clazz)) {
      if (field.getKind() != ElementKind.FIELD) {
        continue;
      }

      if (ClassUtil.notContainEdifactAnnotation(field)) {
        continue;
      }

      if (field.getAnnotation(EdifactMessage.class) != null
          || field.getAnnotation(EdifactSegmentGroup.class) != null
          || field.getAnnotation(EdifactPreamble.class) != null
          || field.getAnnotation(EdifactSegment.class) != null) {
        throw new IllegalStateException(
            "Field '" + field.getSimpleName() + "' in class '" + clazz.getQualifiedName()
                + "' must not be annotated with @EdifactMessage, @EdifactPreamble, "
                + "@EdifactSegment or @EdifactSegmentGroup");
      }

      if (field.getAnnotation(EdifactElement.class) != null) {
        hasEdifactElement = true;
      }
    }

    if (!hasEdifactElement) {
      throw new IllegalStateException("Class '" + clazz.getQualifiedName()
          + "' must have at least one field annotated with @EdifactElement");
    }

    validatePositions(processingEnv, clazz);
  }

  /**
   * Validates that @EdifactElement positions are unique and mostly sequential. Logs a warning if
   * there are gaps in the position sequence.
   *
   * @param processingEnv the annotation processing environment
   * @param clazz         the class element to validate
   */
  private static void validatePositions(ProcessingEnvironment processingEnv, TypeElement clazz) {
    Set<Integer> positions = new HashSet<>();
    List<Integer> positionList = new ArrayList<>();
    Elements elements = processingEnv.getElementUtils();

    // Collect and validate positions of @EdifactElement annotations
    for (Element field : elements.getAllMembers(clazz)) {
      if (field.getKind() != ElementKind.FIELD) {
        continue;
      }

      EdifactElement element = field.getAnnotation(EdifactElement.class);
      if (element != null) {
        int position = element.position();
        if (!positions.add(position)) {

          String errorMessage = "Duplicate position " + position
              + " found in field '" + field.getSimpleName() + "' of class '"
              + clazz.getQualifiedName() + "'";

          processingEnv.getMessager().printMessage(Kind.ERROR,
              errorMessage);

        }
        positionList.add(position);
      }
    }

    // Check for gaps in position sequence
    Collections.sort(positionList);
    if (!positionList.isEmpty()) {
      int start = positionList.getFirst();
      if (start != 0) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.WARNING,
            "The first position in @EdifactElement of class '" + clazz.getQualifiedName()
                + "' must start at 0, but found " + start);
      }
      for (int i = 0; i < positionList.size(); i++) {
        int expected = start + i;
        int actual = positionList.get(i);
        if (actual != expected) {
          processingEnv.getMessager().printMessage(Diagnostic.Kind.WARNING,
              "Gap detected in @EdifactElement positions in class '"
                  + clazz.getQualifiedName()
                  + "': expected position " + expected + " but found " + actual);
        }
      }
    }
  }

  /**
   * Checks if a class is a component, meaning it contains at least one field annotated with.
   *
   * @param clazz    the class element to check
   * @param elements utility for accessing elements
   * @return true if the class is a component, false otherwise
   * @EdifactElement.
   */
  private static boolean isComponent(TypeElement clazz, Elements elements) {
    if (clazz == null) {
      return false;
    }
    for (Element field : elements.getAllMembers(clazz)) {
      if (field.getKind() == ElementKind.FIELD
          && field.getAnnotation(EdifactElement.class) != null) {
        return true;
      }
    }
    return false;
  }

  /**
   * Checks if a type element represents a collection type.
   *
   * @param processingEnv the annotation processing environment
   * @param typeElement   the type element to check
   * @param elements      utility for accessing elements
   * @return true if the type is a collection, false otherwise
   */
  private static boolean isCollectionType(ProcessingEnvironment processingEnv,
                                          TypeElement typeElement, Elements elements) {
    if (typeElement == null) {
      return false;
    }
    TypeMirror collectionType = elements.getTypeElement("java.util.Collection").asType();
    Types types = processingEnv.getTypeUtils();
    TypeMirror erasedType = types.erasure(typeElement.asType());
    TypeMirror erasedCollectionType = types.erasure(collectionType);
    return types.isAssignable(erasedType, erasedCollectionType);
  }

  /**
   * Validates an EDIFACT segment group class. Checks fields for correct annotations, types, and
   * structure.
   *
   * @param processingEnv the annotation processing environment
   * @param clazz         the segment group class element to validate
   * @throws IllegalStateException if validation fails
   */
  public static void validateGroup(ProcessingEnvironment processingEnv, TypeElement clazz) {
    Types types = processingEnv.getTypeUtils();
    boolean hasValidSegmentOrGroup = false;

    validateConstructors(processingEnv, clazz);

    // Warn if validating java.util.List directly
    if (clazz.getQualifiedName().contentEquals("java.util.List")) {
      processingEnv.getMessager().printMessage(Kind.ERROR,
          "validateGroup called on java.util.List — check annotations");
      return;
    }

    Elements elements = processingEnv.getElementUtils();

    // Iterate through fields to validate group structure
    for (Element field : elements.getAllMembers(clazz)) {
      if (field.getKind() != ElementKind.FIELD) {
        continue;
      }

      processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
          "Processing group field '" + field.getSimpleName() + "' in class '"
              + clazz.getQualifiedName()
              + "' with type: " + field.asType());

      if (field.getAnnotation(EdifactMessage.class) != null
          || field.getAnnotation(EdifactElement.class) != null
          || field.getAnnotation(EdifactPreamble.class) != null) {
        throw new IllegalStateException(
            "Field '" + field.getSimpleName() + "' in class '"
                + clazz.getQualifiedName()
                + "' must not be annotated with @EdifactMessage, @EdifactPreamble "
                + "or @EdifactElement");
      }

      hasValidSegmentOrGroup = true;
      validateFieldByType(processingEnv, elements, types, clazz, field);
    }

    if (!hasValidSegmentOrGroup) {
      throw new IllegalStateException("Class '" + clazz.getQualifiedName()
          + "' annotated as a group must have at least one field annotated with "
          + "@EdifactSegment or @EdifactSegmentGroup");
    }
  }

  /**
   * Validates constructors of a class. Ensures that if parameterized constructors exist, a public
   * no-arg constructor is also present.
   *
   * @param processingEnv the annotation processing environment
   * @param clazz         the class element to validate
   * @throws IllegalStateException if validation fails
   */
  private static void validateConstructors(ProcessingEnvironment processingEnv,
                                           TypeElement clazz) {
    Elements elements = processingEnv.getElementUtils();
    boolean hasParameterizedConstructor = false;
    boolean hasPublicNoArgConstructor = false;

    // Iterate through constructors
    for (Element member : elements.getAllMembers(clazz)) {
      if (member.getKind() != ElementKind.CONSTRUCTOR) {
        continue;
      }

      ExecutableElement constructor = (ExecutableElement) member;
      List<? extends VariableElement> parameters = constructor.getParameters();

      if (parameters.isEmpty()) {
        // Check if the constructor is public
        if (constructor.getModifiers().contains(Modifier.PUBLIC)) {
          hasPublicNoArgConstructor = true;
        }
      } else {
        hasParameterizedConstructor = true;
      }
    }

    // Validate constructor requirements
    if (hasParameterizedConstructor && !hasPublicNoArgConstructor) {
      throw new IllegalStateException("Class '" + clazz.getQualifiedName()
          + "' has parameterized constructors but lacks a public no-arg constructor");
    }
  }
}
