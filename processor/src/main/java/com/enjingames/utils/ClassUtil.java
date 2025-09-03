package com.enjingames.utils;

import com.enjingames.Constants;
import java.lang.annotation.Annotation;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.WildcardType;

/**
 * Utility class for working with Java class elements and types during annotation processing.
 */
public class ClassUtil {

  /**
   * Creates a new instance of {@code ClassUtil}.
   */
  private ClassUtil() {
    // No initialization required
  }

  /**
   * Returns the package name where generated classes for the given type should be placed.
   *
   * @param processingEnv the processing environment
   * @param typeElement   the type element to get the package for
   * @return the generated package name (original package + ".generated")
   */
  public static String getGeneratedPackage(ProcessingEnvironment processingEnv,
                                           TypeElement typeElement) {
    String originalPackage = processingEnv.getElementUtils()
        .getPackageOf(typeElement)
        .getQualifiedName()
        .toString();
    return originalPackage + ".generated";
  }

  /**
   * Returns the fully qualified name of the generated class for the given type.
   *
   * @param processingEnv the processing environment
   * @param typeElement   the type element to get the generated name for
   * @return the fully qualified generated class name
   */
  public static String getGeneratedName(ProcessingEnvironment processingEnv,
                                        TypeElement typeElement) {
    return getGeneratedPackage(processingEnv, typeElement) + "." + typeElement.getSimpleName();
  }

  /**
   * Returns the package name of a given element.
   *
   * @param type the element to get package for
   * @return package name as string
   */
  public static String getPackage(Element type) {
    PackageElement packageElement = (PackageElement) type.getEnclosingElement();
    return packageElement.getQualifiedName().toString();
  }

  /**
   * Checks if the element does NOT have any EDIFACT-related annotations.
   *
   * @param element the element to check
   * @return true if element does NOT contain any EDIFACT annotations, false otherwise
   */
  public static boolean notContainEdifactAnnotation(Element element) {
    for (Class<? extends Annotation> annotationType : Constants.EDIFACT_ANNOTATIONS) {
      if (element.getAnnotation(annotationType) != null) {
        return false;
      }
    }
    return true;
  }

  /**
   * Returns the fully qualified name of a given type element.
   *
   * @param type the type element
   * @return fully qualified name as string
   */
  public static String getQualifiedName(TypeElement type) {
    return type.getQualifiedName().toString();
  }

  /**
   * Returns the fully qualified name of a given type mirror. Handles declared types, arrays, type
   * variables, wildcards, and primitives.
   *
   * @param type the type mirror
   * @return fully qualified type name as string
   */
  public static String getQualifiedName(TypeMirror type) {
    switch (type.getKind()) {
      case DECLARED:
        Element element = ((DeclaredType) type).asElement();
        if (element instanceof TypeElement) {
          return ((TypeElement) element).getQualifiedName().toString();
        }
        return element.toString();

      case ARRAY:
        ArrayType arrayType = (ArrayType) type;
        return getQualifiedName(arrayType.getComponentType()) + "[]";

      case TYPEVAR:
        // Type variable (e.g. T)
        return type.toString();

      case WILDCARD:
        WildcardType wildcard = (WildcardType) type;
        TypeMirror extendsBound = wildcard.getExtendsBound();
        TypeMirror superBound = wildcard.getSuperBound();
        if (extendsBound != null) {
          return "? extends " + getQualifiedName(extendsBound);
        } else if (superBound != null) {
          return "? super " + getQualifiedName(superBound);
        } else {
          return "?";
        }

      default:
        return type.toString();
    }
  }


  /**
   * Returns the fully name of a given type mirror. Handles declared types, arrays, type
   * variables, wildcards, and primitives.
   *
   * @param type the type mirror
   * @return fully type name as string
   */
  public static String getName(TypeMirror type) {
    switch (type.getKind()) {
      case DECLARED:
        Element element = ((DeclaredType) type).asElement();
        if (element instanceof TypeElement) {
          return element.getSimpleName().toString();
        }
        return element.toString();

      case ARRAY:
        ArrayType arrayType = (ArrayType) type;
        return getName(arrayType.getComponentType()) + "[]";

      case TYPEVAR:
        // Type variable (e.g. T)
        return type.toString();

      case WILDCARD:
        WildcardType wildcard = (WildcardType) type;
        TypeMirror extendsBound = wildcard.getExtendsBound();
        TypeMirror superBound = wildcard.getSuperBound();
        if (extendsBound != null) {
          return "? extends " + getName(extendsBound);
        } else if (superBound != null) {
          return "? super " + getName(superBound);
        } else {
          return "?";
        }

      default:
        return type.toString();
    }
  }

  /**
   * Checks if the given field is a collection or array type. Collection means either an array or
   * something assignable to java.util.List.
   *
   * @param processingEnv the processing environment
   * @param field         the variable element to check
   * @return true if field is a collection or array, false otherwise
   */
  public static boolean isCollection(ProcessingEnvironment processingEnv, VariableElement field) {
    TypeMirror type = field.asType();
    return type.getKind() == TypeKind.ARRAY
        || (type instanceof DeclaredType && isSubtypeOfList(processingEnv, (DeclaredType) type));
  }

  /**
   * Checks if the given declared type is a subtype of java.util.List.
   *
   * @param processingEnv the processing environment
   * @param type          the declared type to check
   * @return true if type is or extends List, false otherwise
   */
  public static boolean isSubtypeOfList(ProcessingEnvironment processingEnv, DeclaredType type) {
    String rawType = ((TypeElement) type.asElement()).getQualifiedName().toString();
    if (rawType.equals("java.util.List")) {
      return true;
    }
    return processingEnv.getTypeUtils()
        .isAssignable(type,
            processingEnv.getElementUtils().getTypeElement("java.util.List").asType());
  }

  /**
   * Checks if the given type is either an array or a subtype of List or ArrayList.
   *
   * @param processingEnv the processing environment
   * @param type          the type mirror to check
   * @return true if type is collection or array, false otherwise
   */
  public static boolean isCollectionOrArrayType(ProcessingEnvironment processingEnv,
                                                TypeMirror type) {
    if (type instanceof ArrayType) {
      return true;
    }
    if (type instanceof DeclaredType) {
      return processingEnv.getTypeUtils().isAssignable(type,
          processingEnv.getTypeUtils().erasure(
              processingEnv.getElementUtils().getTypeElement("java.util.List").asType()))
          || processingEnv.getTypeUtils().isAssignable(type,
          processingEnv.getTypeUtils().erasure(
              processingEnv.getElementUtils().getTypeElement("java.util.ArrayList")
                  .asType()));
    }
    return false;
  }
}
