package com.enjingames.generators;

import com.enjingames.FreemarkerConfigFacade;
import com.enjingames.edifact.annotations.EdifactElement;
import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.edifact.annotations.EdifactSegment;
import com.enjingames.edifact.annotations.EdifactSegmentGroup;
import com.enjingames.utils.ClassUtil;
import com.enjingames.utils.EdifactUtil;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.tools.JavaFileObject;

/**
 * Implementation of the {@link Generator} interface that generates schema classes based on
 * annotated EDIFACT models.
 * <p>
 * This class traverses the model's annotated structure recursively, collects metadata from
 * segments, segment groups, and messages, and produces Java source files
 * using FreeMarker templates.
 * It supports limiting recursion depth to avoid excessively deep or cyclic structures.
 * </p>
 */
public class SchemaGeneratorImpl implements Generator {

  private final FreemarkerConfigFacade freemarkerConfig;
  private final Filer filer;
  private final Set<String> generated = new HashSet<>();
  private final ProcessingEnvironment processingEnv;

  /**
   * Constructs a new SchemaGeneratorImpl.
   *
   * @param freemarkerConfig the FreeMarker configuration for template processing
   * @param processingEnv    the annotation processing environment used for generating source files
   */
  public SchemaGeneratorImpl(FreemarkerConfigFacade freemarkerConfig,
                             ProcessingEnvironment processingEnv) {
    this.processingEnv = processingEnv;
    this.filer = processingEnv.getFiler();
    this.freemarkerConfig = freemarkerConfig;
  }

  @Override
  public void complete() {

  }

  @Override
  public void handle(TypeElement typeElement) {
    handle(typeElement, true);
  }

  /**
   * Internal recursive method to process the EDIFACT annotated model and generate schema classes.
   *
   * @param typeElement the current type element to process
   * @param isRoot      flag indicating if this is the root model element
   */
  public void handle(TypeElement typeElement, boolean isRoot) {

    String fullClassName = typeElement.getQualifiedName().toString();
    if (generated.contains(fullClassName)) {
      return;
    }

    generated.add(fullClassName);

    if (isRoot) {
      generateDocumentSchema(typeElement);
    }

    String className = typeElement.getSimpleName() + "Schema";
    Map<String, List<Integer>> indexMap = new LinkedHashMap<>();
    List<Map<String, Object>> segmentElements = new ArrayList<>();
    int indexCounter = 0;

    for (Element enclosed : typeElement.getEnclosedElements()) {
      if (!(enclosed instanceof VariableElement field)) {
        continue;
      }

      EdifactSegment segment = field.getAnnotation(EdifactSegment.class);
      EdifactSegmentGroup segmentGroup = field.getAnnotation(EdifactSegmentGroup.class);
      EdifactMessage message = field.getAnnotation(EdifactMessage.class);

      if (segment != null || segmentGroup != null || message != null) {
        String segName = segment != null
            ? segment.name()
            : message != null ? message.name() : "";

        if (segment != null) {
          indexMap.computeIfAbsent(segName, k -> new ArrayList<>()).add(indexCounter);
        } else if (segmentGroup != null) {
          TypeMirror groupType = EdifactUtil.getGroupType(field);
          if (groupType != null) {
            Element groupElement = processingEnv.getTypeUtils().asElement(groupType);
            if (groupElement instanceof TypeElement) {
              String firstSegmentName = EdifactUtil.getFirstSegmentName(
                  (TypeElement) groupElement);
              if (firstSegmentName != null) {
                indexMap.computeIfAbsent(firstSegmentName, k -> new ArrayList<>())
                    .add(indexCounter);
              }
            }
          }
        }

        Map<String, Object> segmentData = collectSegmentElements(field, indexCounter);
        if (!segmentData.isEmpty()) {
          segmentElements.add(segmentData);
        }
        indexCounter++;

        boolean isGroup =
            segmentGroup != null
                || ClassUtil.isCollection(processingEnv, field)
                || message != null;

        if (isGroup) {
          TypeMirror groupType = EdifactUtil.getGroupType(field);
          if (groupType != null) {
            Element groupElement = processingEnv.getTypeUtils().asElement(groupType);
            if (groupElement instanceof TypeElement) {
              handle((TypeElement) groupElement, false);
            }
          }
        }
      }
    }

    String targetPackage = ClassUtil.getGeneratedPackage(processingEnv, typeElement);
    Map<String, Object> templateData = new HashMap<>();
    templateData.put("packageName", targetPackage);
    templateData.put("className", className);
    templateData.put("indexMap", indexMap);
    templateData.put("segmentElements", segmentElements);

    try {
      Template template = freemarkerConfig.getTemplate("Schema.ftl");
      JavaFileObject sourceFile = filer.createSourceFile(targetPackage + "." + className);
      try (Writer writer = sourceFile.openWriter()) {
        template.process(templateData, writer);
      }
    } catch (IOException | TemplateException e) {
      processingEnv.getMessager().printMessage(javax.tools.Diagnostic.Kind.ERROR,
          "Failed to generate schema for " + typeElement.getSimpleName() + ": "
              + e.getMessage());
    }
  }

  /**
   * Collects metadata about a segment, segment group, or message field for schema generation.
   *
   * @param field the variable element representing the segment or group field
   * @param index the index position of this segment in the containing model
   * @return a map containing segment metadata used in template processing
   */
  private Map<String, Object> collectSegmentElements(VariableElement field, int index) {
    Map<String, Object> segmentData = new HashMap<>();
    EdifactSegment segment = field.getAnnotation(EdifactSegment.class);
    EdifactSegmentGroup segmentGroup = field.getAnnotation(EdifactSegmentGroup.class);
    EdifactMessage message = field.getAnnotation(EdifactMessage.class);

    if (segment == null && segmentGroup == null && message == null) {
      return segmentData;
    }

    TypeMirror fieldType = field.asType();

    String segmentName = "";
    if (segment != null) {
      segmentName = segment.name();
    } else if (segmentGroup != null) {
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
    } else {
      segmentName = message.name();
    }

    segmentName = segmentName.isEmpty()
        ? ClassUtil.getName(field.asType()) + "." + field.getSimpleName()
        : segmentName;

    boolean isGroup = segmentGroup != null
        || ClassUtil.isCollection(processingEnv, field)
        || message != null;
    boolean isCollection = ClassUtil.isCollection(processingEnv, field);
    boolean isArray = fieldType.getKind() == TypeKind.ARRAY;

    segmentData.put("name", segmentName);
    segmentData.put("index", index);
    segmentData.put("isGroup", isGroup);
    segmentData.put("isCollection", isCollection);
    segmentData.put("isArray", isArray);
    segmentData.put("isRequireCaching", true);

    List<Map<String, Object>> elements = new ArrayList<>();
    if (!isGroup) {
      Element typeElement = processingEnv.getTypeUtils().asElement(fieldType);
      if (typeElement instanceof TypeElement) {
        for (Element enclosed : typeElement.getEnclosedElements()) {
          if (!(enclosed instanceof VariableElement subField)) {
            continue;
          }
          EdifactElement element = subField.getAnnotation(EdifactElement.class);
          if (element != null) {
            Map<String, Object> elementData = new HashMap<>();

            String subElementName = element.name().isEmpty()
                ? ClassUtil.getName(typeElement.asType()) + "." + subField.getSimpleName()
                : element.name();

            elementData.put("name", subElementName);
            elementData.put("format", element.format());
            elementData.put("position", element.position());
            elementData.put("isComponent", false);

            TypeMirror subFieldType = subField.asType();
            Element subTypeElement = processingEnv.getTypeUtils()
                .asElement(subFieldType);
            if (subTypeElement instanceof TypeElement) {
              List<Map<String, Object>> children = EdifactUtil.collectChildElements(
                  (TypeElement) subTypeElement);
              if (!children.isEmpty()) {
                elementData.put("isComponent", true);
                elementData.put("children", children);
              }
            }
            elements.add(elementData);
          }
        }
      }
    }

    segmentData.put("elements", elements);
    return segmentData;
  }

  /**
   * Generates a root document schema class for the EDIFACT message model.
   *
   * @param rootModel the root type element representing the EDIFACT message
   */
  private void generateDocumentSchema(TypeElement rootModel) {

    Map<String, List<Integer>> indexMap = new LinkedHashMap<>();
    List<Map<String, Object>> segmentElements = new ArrayList<>();
    int[] indexCounter = {0};

    collectDocumentSegmentsRecursively(rootModel, indexMap, segmentElements,
        indexCounter);

    String targetPackage = ClassUtil.getGeneratedPackage(processingEnv, rootModel);
    Map<String, Object> data = new HashMap<>();
    data.put("packageName", targetPackage);
    data.put("className", rootModel.getSimpleName() + "DocumentSchema");
    data.put("indexMap", indexMap);
    data.put("segmentElements", segmentElements);

    try {
      Template template = freemarkerConfig.getTemplate("Schema.ftl");
      JavaFileObject file = filer.createSourceFile(
          targetPackage + "." + data.get("className"));
      try (Writer writer = file.openWriter()) {
        template.process(data, writer);
      }
      processingEnv.getMessager().printMessage(javax.tools.Diagnostic.Kind.NOTE,
          "Successfully generated document schema: " + targetPackage + "." + data.get(
              "className"));
    } catch (TemplateException | IOException e) {
      processingEnv.getMessager().printMessage(javax.tools.Diagnostic.Kind.ERROR,
          "Failed to generate DocumentSchema for " + rootModel.getSimpleName() + ": "
              + e.getMessage());
    }
  }

  /**
   * Recursively collects segments and segment groups from nested model fields to build a flat
   * list and metadata map for the document schema.
   *
   * @param model           the current model type element being processed
   * @param indexMap        a map from segment names to lists of their index positions
   * @param segmentElements a list to accumulate detailed segment metadata maps
   * @param indexCounter    a single-element array holding the current index counter (mutable)
   */
  private void collectDocumentSegmentsRecursively(TypeElement model,
                                                  Map<String, List<Integer>> indexMap,
                                                  List<Map<String, Object>> segmentElements,
                                                  int[] indexCounter) {

    for (Element enclosed : model.getEnclosedElements()) {
      if (!(enclosed instanceof VariableElement field)) {
        continue;
      }

      EdifactSegment segment = field.getAnnotation(EdifactSegment.class);
      EdifactSegmentGroup segmentGroup = field.getAnnotation(EdifactSegmentGroup.class);
      EdifactMessage message = field.getAnnotation(EdifactMessage.class);

      if (segment == null && segmentGroup == null && message == null) {
        continue;
      }

      String name =
          segment != null
              ? segment.name()
              : message != null ? message.name() : "";

      boolean isGroup = segmentGroup != null
          || ClassUtil.isCollection(processingEnv, field)
          || message != null;

      if (segment != null) {
        indexMap.computeIfAbsent(name, k -> new ArrayList<>()).add(indexCounter[0]);
        Map<String, Object> segmentData = collectSegmentElements(field, indexCounter[0]);
        if (!segmentData.isEmpty()) {
          segmentElements.add(segmentData);
        }
        indexCounter[0]++;
      }

      if (isGroup) {
        TypeMirror groupType = EdifactUtil.getGroupType(field);
        if (groupType != null) {
          Element element = processingEnv.getTypeUtils().asElement(groupType);
          if (element instanceof TypeElement) {
            collectDocumentSegmentsRecursively((TypeElement) element,
                indexMap, segmentElements, indexCounter);
          }
        }
      }
    }
  }
}
