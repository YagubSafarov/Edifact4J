package com.enjingames.generators;

import com.enjingames.FreemarkerConfigFacade;
import com.enjingames.edifact.annotations.EdifactElement;
import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.edifact.annotations.EdifactPreamble;
import com.enjingames.edifact.annotations.EdifactSegment;
import com.enjingames.edifact.annotations.EdifactSegmentGroup;
import com.enjingames.utils.ClassUtil;
import com.enjingames.utils.EdifactUtil;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;

/**
 * Implementation of the {@link Generator} interface that generates serializer classes for
 * EDIFACT message model classes annotated with EDIFACT annotations.
 * <p>
 * This generator analyzes the structure of the annotated classes, including segments,
 * segment groups, and elements, and generates Java source code for serializers using
 * FreeMarker templates.
 * </p>
 */
public class SerializerGeneratorImpl implements Generator {

  private final FreemarkerConfigFacade freemarkerConfig;
  private final Filer filer;
  private final Set<String> generated = new HashSet<>();
  private final ProcessingEnvironment processingEnv;

  /**
   * Constructs a new serializer generator.
   *
   * @param freemarkerConfig FreeMarker configuration used to load templates
   * @param processingEnv    annotation processing environment for generating files and logging
   */
  public SerializerGeneratorImpl(FreemarkerConfigFacade freemarkerConfig,
                                 ProcessingEnvironment processingEnv) {
    this.processingEnv = processingEnv;
    this.filer = processingEnv.getFiler();
    this.freemarkerConfig = freemarkerConfig;
  }

  @Override
  public void complete() {

  }

  /**
   * Entry point to generate a serializer for the given type element.
   *
   * @param typeElement the root EDIFACT model class to generate serializer for
   */
  @Override
  public void handle(TypeElement typeElement) {
    handle(typeElement, true);
  }

  /**
   * Entry point to generate a serializer for the given type element.
   *
   * @param typeElement the root EDIFACT model class to generate serializer for
   * @param isRoot indicates whether the type element is the root model
   */
  public void handle(TypeElement typeElement, boolean isRoot) {

    String fullClassName = typeElement.getQualifiedName().toString();
    if (generated.contains(fullClassName)) {
      return;
    }
    generated.add(fullClassName);

    List<Map<String, Object>> segments = new ArrayList<>();
    List<String> imports = new ArrayList<>();
    imports.add("com.enjingames.edifact.core.*");
    imports.add("java.time.LocalDate");
    imports.add("java.time.LocalTime");
    imports.add(fullClassName);
    imports.add(ClassUtil.getGeneratedName(processingEnv, typeElement) + "Schema");

    boolean hasPreamble = false;
    int segmentIndex = 0;

    for (Element enclosed : typeElement.getEnclosedElements()) {
      if (!(enclosed instanceof VariableElement field)) {
        continue;
      }

      EdifactSegment segment = field.getAnnotation(EdifactSegment.class);
      EdifactSegmentGroup segmentGroup = field.getAnnotation(EdifactSegmentGroup.class);
      EdifactMessage message = field.getAnnotation(EdifactMessage.class);

      if (field.getAnnotation(EdifactPreamble.class) != null) {
        hasPreamble = true;
      }

      if (segment != null || segmentGroup != null) {
        Map<String, Object> segmentData = collectSegmentData(field, segmentIndex);
        if (!segmentData.isEmpty()) {
          segments.add(segmentData);
          segmentIndex++;
        }
      }

      if (segmentGroup != null
          || ClassUtil.isCollection(processingEnv, field)
          || message != null) {

        TypeMirror groupType = EdifactUtil.getGroupType(field);

        if (groupType != null) {

          Element groupElement = processingEnv.getTypeUtils().asElement(groupType);

          if (groupElement instanceof TypeElement) {
            handle((TypeElement) groupElement, false);
          }

        }
      }
    }

    String targetPackage = ClassUtil.getGeneratedPackage(processingEnv, typeElement);
    String className = typeElement.getSimpleName() + "Serializer";
    String modelClassName = typeElement.getSimpleName().toString();

    Map<String, Object> templateData = new HashMap<>();
    templateData.put("packageName", targetPackage);
    templateData.put("className", className);
    templateData.put("modelClassName", modelClassName);
    templateData.put("modelClassPackage", ClassUtil.getPackage(typeElement));
    templateData.put("modelFullClassName", fullClassName);
    templateData.put("segments", segments);
    templateData.put("imports", imports);
    templateData.put("hasPreamble", hasPreamble);
    templateData.put("isRoot", isRoot);

    try {
      Template template = freemarkerConfig.getTemplate("Serializer.ftl");
      JavaFileObject sourceFile = filer.createSourceFile(targetPackage + "." + className);
      try (Writer writer = sourceFile.openWriter()) {
        template.process(templateData, writer);
      }
      processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
          "Successfully generated serializer: " + targetPackage + "." + className);
    } catch (IOException | TemplateException e) {
      processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
          "Failed to generate serializer for " + typeElement.getSimpleName() + ": "
              + e.getMessage());
    }
  }

  /**
   * Collects metadata for a single EDIFACT segment or segment group field.
   *
   * @param field        the field element representing the segment or group
   * @param segmentIndex the index of this segment in the parent model
   * @return a map containing metadata about the segment used for template generation
   */
  private Map<String, Object> collectSegmentData(VariableElement field, int segmentIndex) {
    Map<String, Object> segmentData = new HashMap<>();
    EdifactSegment segment = field.getAnnotation(EdifactSegment.class);
    EdifactSegmentGroup segmentGroup = field.getAnnotation(EdifactSegmentGroup.class);
    if (segment == null && segmentGroup == null) {
      return segmentData;
    }

    String segmentName = "";
    TypeMirror fieldType = field.asType();
    String fieldName = field.getSimpleName().toString();
    TypeMirror elementType = fieldType;

    boolean isArray = fieldType.getKind() == TypeKind.ARRAY;

    if (isArray) {
      elementType = ((ArrayType) fieldType).getComponentType();
    } else if (ClassUtil.isCollection(processingEnv, field)
        && fieldType instanceof DeclaredType) {
      elementType = ((DeclaredType) fieldType).getTypeArguments().getFirst();
    }

    if (segment != null) {
      segmentName = segment.name();
    } else {
      TypeMirror groupType = EdifactUtil.getGroupType(field);
      if (groupType != null) {
        Element groupElement = processingEnv.getTypeUtils().asElement(groupType);
        if (groupElement instanceof TypeElement) {
          segmentName = EdifactUtil.getFirstSegmentName((TypeElement) groupElement);
          if (segmentName == null) {
            segmentName = "";
          }
        }
      }
    }

    boolean isGroup = segmentGroup != null || ClassUtil.isCollection(processingEnv, field);
    String capitalizedFieldName = capitalize(fieldName);

    segmentData.put("name", segmentName);
    segmentData.put("fieldName", fieldName);
    segmentData.put("capitalizedFieldName", capitalizedFieldName);
    segmentData.put("isGroup", isGroup);
    segmentData.put("isArray", isArray);
    segmentData.put("isCollection", ClassUtil.isCollection(processingEnv, field) && !isArray);
    segmentData.put("index", segmentIndex);
    segmentData.put("elementType", elementType.toString());

    if (isGroup) {
      TypeMirror groupType = EdifactUtil.getGroupType(field);
      if (groupType != null) {
        Element groupElement = processingEnv.getTypeUtils().asElement(groupType);
        if (groupElement instanceof TypeElement) {
          segmentData.put("modelClassName", groupElement.getSimpleName().toString());
          segmentData.put("modelClassPackage", ClassUtil.getPackage(groupElement));
        }
      }
    }

    List<Map<String, Object>> elements = new ArrayList<>();
    if (!isGroup) {
      Element typeElement = processingEnv.getTypeUtils().asElement(fieldType);
      if (typeElement instanceof TypeElement) {
        elements = collectElementData((TypeElement) typeElement, fieldName);
      }
    }

    segmentData.put("elements", elements);
    return segmentData;
  }

  /**
   * Collects metadata for individual EDIFACT elements inside a segment.
   *
   * @param typeElement     the segment class type element
   * @param parentFieldName the name of the field in the parent segment holding these elements
   * @return list of maps containing element metadata for template processing
   */
  private List<Map<String, Object>> collectElementData(TypeElement typeElement,
                                                       String parentFieldName) {
    List<Map<String, Object>> elements = new ArrayList<>();
    for (Element enclosed : typeElement.getEnclosedElements()) {
      if (!(enclosed instanceof VariableElement subField)) {
        continue;
      }
      EdifactElement element = subField.getAnnotation(EdifactElement.class);
      if (element != null) {
        Map<String, Object> elementData = new HashMap<>();
        String fieldName = subField.getSimpleName().toString();
        String capitalizedFieldName = capitalize(fieldName);
        TypeMirror fieldType = subField.asType();

        elementData.put("name", element.name());
        elementData.put("position", element.position());
        elementData.put("format", element.format());
        elementData.put("fieldName", fieldName);
        elementData.put("capitalizedFieldName", capitalizedFieldName);
        elementData.put("type", ClassUtil.getQualifiedName(fieldType));
        elementData.put("segmentFieldName", parentFieldName);
        elementData.put("segmentCapitalizedFieldName", capitalize(parentFieldName));

        Element subTypeElement = processingEnv.getTypeUtils().asElement(fieldType);

        List<Map<String, Object>> children = new ArrayList<>();
        if (subTypeElement instanceof TypeElement) {
          children = EdifactUtil.collectChildElements((TypeElement) subTypeElement);
        }
        elementData.put("isComponent", !children.isEmpty());
        elementData.put("children", children);

        elements.add(elementData);
      }
    }
    elements.sort(Comparator.comparingInt(e -> (Integer) e.get("position")));
    return elements;
  }

  /**
   * Capitalizes the first letter of the given string.
   *
   * @param str the input string
   * @return the string with its first character capitalized, or the original string if null/empty
   */
  private String capitalize(String str) {
    return EdifactUtil.capitalize(str);
  }
}
