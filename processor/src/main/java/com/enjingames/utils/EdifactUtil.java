package com.enjingames.utils;

import com.enjingames.edifact.annotations.EdifactElement;
import com.enjingames.edifact.annotations.EdifactSegment;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

/**
 * Utility class with helper methods for EDIFACT annotation processing.
 */
public class EdifactUtil {

  /**
   * Private constructor to prevent instantiation.
   */
  private EdifactUtil() {
    // No initialization required
  }

  /**
   * Returns the name of the first EDIFACT segment found in the given type element.
   *
   * @param typeElement the type element to inspect
   * @return the segment name if found, or null otherwise
   */
  public static String getFirstSegmentName(TypeElement typeElement) {
    for (Element enclosed : typeElement.getEnclosedElements()) {
      if (!(enclosed instanceof VariableElement field)) {
        continue;
      }
      EdifactSegment segment = field.getAnnotation(EdifactSegment.class);
      if (segment != null) {
        return segment.name();
      }
    }
    return null;
  }

  /**
   * Retrieves the underlying element type of a group field. If the field is an array, returns the
   * component type. If the field is a generic collection, returns the first type argument.
   * Otherwise returns the type itself or null if unknown.
   *
   * @param field the variable element representing the field
   * @return the element type of the group or null if unavailable
   */
  public static TypeMirror getGroupType(VariableElement field) {
    TypeMirror type = field.asType();
    if (type.getKind() == TypeKind.ARRAY) {
      return ((ArrayType) type).getComponentType();
    }
    if (type instanceof DeclaredType) {
      List<? extends TypeMirror> typeArgs = ((DeclaredType) type).getTypeArguments();
      if (!typeArgs.isEmpty()) {
        return typeArgs.getFirst();
      }
      return type;
    }
    return null;
  }

  /**
   * Collects all child elements annotated with @EdifactElement from the given type element. Each
   * child element is represented as a map with metadata about the element.
   *
   * @param typeElement the type element to collect child elements from
   * @return a sorted list of maps containing child element metadata
   */
  public static List<Map<String, Object>> collectChildElements(TypeElement typeElement) {
    List<Map<String, Object>> children = new ArrayList<>();
    for (Element enclosed : typeElement.getEnclosedElements()) {
      if (!(enclosed instanceof VariableElement field)) {
        continue;
      }
      EdifactElement element = field.getAnnotation(EdifactElement.class);
      if (element != null) {
        Map<String, Object> childData = new HashMap<>();

        String elementName = element.name().isEmpty()
            ? typeElement.getSimpleName() + "." + field.getSimpleName()
            : element.name();

        childData.put("name", elementName);
        childData.put("position", element.position());
        childData.put("format", element.format());
        childData.put("fieldName", field.getSimpleName().toString());
        childData.put("capitalizedFieldName", capitalize(field.getSimpleName().toString()));
        childData.put("type", ClassUtil.getQualifiedName(field.asType()));
        children.add(childData);
      }
    }
    // Sort by the position attribute to preserve order
    children.sort(Comparator.comparingInt(e -> (Integer) e.get("position")));
    return children;
  }

  /**
   * Capitalizes the first character of the given string.
   *
   * @param str the string to capitalize
   * @return the string with the first character capitalized,
   *     or the original string if {@code null} or empty
   */
  public static String capitalize(String str) {
    if (str == null || str.isEmpty()) {
      return str;
    }
    return str.substring(0, 1).toUpperCase(Locale.US) + str.substring(1);
  }
}
