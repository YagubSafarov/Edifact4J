package com.enjingames.generators;

import com.enjingames.FreemarkerConfigFacade;
import com.enjingames.edifact.annotations.EdifactElement;
import com.enjingames.edifact.annotations.EdifactPreamble;
import com.enjingames.edifact.annotations.EdifactSegment;
import com.enjingames.edifact.annotations.EdifactSegmentGroup;
import com.enjingames.misc.ModelsMap;
import com.enjingames.utils.ClassUtil;
import com.enjingames.utils.ModelsMapUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;
import javax.tools.Diagnostic.Kind;
import javax.tools.JavaFileObject;

/**
 * Generator for builder classes for EDIFACT segments and segment groups.
 */
public class EdifactBuilderGenerator implements Generator {

  private final Filer filer;
  private final Types types;
  private final FreemarkerConfigFacade freemarkerConfig;
  private final ProcessingEnvironment processingEnv;
  private final Set<String> generatedBuilders = new HashSet<>();
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final ModelsMap modelsMap;

  /**
   * Constructs the generator with Freemarker config and processing environment.
   *
   * @param freemarkerConfig the Freemarker configuration facade used to load templates
   * @param processingEnv    the annotation processing environment
   */
  public EdifactBuilderGenerator(FreemarkerConfigFacade freemarkerConfig,
                                 ProcessingEnvironment processingEnv) {
    this.filer = processingEnv.getFiler();
    this.processingEnv = processingEnv;
    this.types = processingEnv.getTypeUtils();
    this.freemarkerConfig = freemarkerConfig;

    modelsMap = ModelsMapUtil.readModelMaps(filer, objectMapper);
  }

  @Override
  public void handle(TypeElement typeElement) {
    generateBuilder(typeElement, true, null);
  }

  @Override
  public void complete() {
    if (!modelsMap.getMap().isEmpty()) {
      try {
        ModelsMapUtil.save(filer, objectMapper, modelsMap);
      } catch (IOException e) {
        processingEnv.getMessager().printMessage(Kind.ERROR, e.getMessage());
      }
    }
  }

  /**
   * Generates a builder for the given EDIFACT type.
   */
  private void generateBuilder(TypeElement typeElement,
                               boolean isRoot,
                               String rootClassName) {

    String className = typeElement.getSimpleName() + "Builder";
    String fullPackageName = ClassUtil.getGeneratedPackage(processingEnv, typeElement);
    String qualifiedName = fullPackageName + '.' + className;

    if (isRoot) {
      rootClassName = ClassUtil.getQualifiedName(typeElement);
    }

    if (!generatedBuilders.add(qualifiedName)) {
      return;
    }

    processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
        "Generating builder for group: " + qualifiedName);

    Map<String, Object> dataModel = new HashMap<>();
    dataModel.put("packageName", fullPackageName);
    dataModel.put("className", className);
    dataModel.put("modelClass", typeElement.getSimpleName().toString());
    dataModel.put("modelType", typeElement.asType().toString());
    dataModel.put("schemaClass", typeElement.getSimpleName() + "Schema");
    dataModel.put("documentSchemaClass", typeElement.getSimpleName() + "DocumentSchema");
    dataModel.put("isRoot", isRoot);

    boolean hasPreamble = typeElement.getEnclosedElements().stream()
        .anyMatch(e -> e.getKind() == ElementKind.FIELD
            && e.getAnnotation(EdifactPreamble.class) != null);
    dataModel.put("hasPreamble", hasPreamble);

    for (Element element : typeElement.getEnclosedElements()) {
      if (element.getKind() != ElementKind.FIELD) {
        continue;
      }
      EdifactSegment segment = element.getAnnotation(EdifactSegment.class);
      if (segment != null && !ClassUtil.isCollectionOrArrayType(processingEnv,
          element.asType())) {
        TypeMirror fieldType = element.asType();
        TypeElement fieldTypeElement = (TypeElement) types.asElement(fieldType);
        if (fieldTypeElement != null && hasEdifactElements(fieldTypeElement)) {
          generateBuilderForSegment(fieldTypeElement, rootClassName);
        }
      }
    }

    for (Element element : typeElement.getEnclosedElements()) {
      if (element.getKind() != ElementKind.FIELD) {
        continue;
      }

      EdifactSegmentGroup segmentGroup = element.getAnnotation(EdifactSegmentGroup.class);
      TypeMirror fieldType = element.asType();
      TypeMirror elementType = fieldType;

      if (fieldType instanceof ArrayType arrayType) {
        elementType = arrayType.getComponentType();
      } else if (ClassUtil.isCollectionOrArrayType(processingEnv, fieldType)) {
        elementType = ((DeclaredType) fieldType).getTypeArguments().getFirst();
      }

      if (segmentGroup != null || ClassUtil.isCollectionOrArrayType(processingEnv,
          fieldType)) {
        TypeElement fieldTypeElement = (TypeElement) types.asElement(elementType);
        if (fieldTypeElement != null) {
          generateBuilder(fieldTypeElement, false, rootClassName);
        } else {
          processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
              "Unable to resolve type for field '" + element.getSimpleName()
                  + "' in class '"
                  + typeElement.getQualifiedName() + "'");
        }
      }
    }

    List<Map<String, Object>> segments = buildSegmentMetadata(typeElement);
    dataModel.put("segments", segments);

    try {
      Template template = freemarkerConfig.getTemplate("GroupBuilderTemplate.ftl");
      JavaFileObject sourceFile = filer.createSourceFile(qualifiedName);
      try (Writer writer = new OutputStreamWriter(sourceFile.openOutputStream(),
          StandardCharsets.UTF_8)) {
        template.process(dataModel, writer);
      }

      modelsMap.addRoot(ClassUtil.getQualifiedName(typeElement), rootClassName);

      processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
          "Successfully generated group builder: " + qualifiedName);
    } catch (IOException | TemplateException e) {
      processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
          "Error generating builder for " + typeElement.getQualifiedName() + ": "
              + e.getMessage());
    }

  }

  /**
   * Generates a builder for a segment type.
   *
   * @param typeElement the TypeElement representing the segment class
   * @param rootClassName the name of the root class for the segment
   */
  public void generateBuilderForSegment(TypeElement typeElement, String rootClassName) {
    String className = typeElement.getSimpleName() + "SegmentBuilder";
    String fullPackageName = ClassUtil.getGeneratedPackage(processingEnv, typeElement);
    String qualifiedName = fullPackageName + '.' + className;

    if (!generatedBuilders.add(qualifiedName)) {
      return;
    }

    Map<String, Object> dataModel = new HashMap<>();
    dataModel.put("packageName", fullPackageName);
    dataModel.put("isSegment", true);
    dataModel.put("className", className);
    dataModel.put("modelClass", typeElement.getSimpleName().toString());
    dataModel.put("modelType", typeElement.asType().toString());

    List<Map<String, Object>> elements = typeElement.getEnclosedElements().stream()
        .filter(e -> e.getKind() == ElementKind.FIELD
            && e.getAnnotation(EdifactElement.class) != null)
        .map(this::buildElementMetadata)
        .sorted(Comparator.comparing(e -> (Integer) e.get("position")))
        .collect(Collectors.toList());

    dataModel.put("elements", elements);

    try {
      Template template = freemarkerConfig.getTemplate("DataBuilderTemplate.ftl");
      JavaFileObject sourceFile = filer.createSourceFile(qualifiedName, (Element[]) null);
      try (Writer writer = new OutputStreamWriter(sourceFile.openOutputStream(),
          StandardCharsets.UTF_8)) {
        template.process(dataModel, writer);
      }

      modelsMap.addRoot(ClassUtil.getQualifiedName(typeElement), rootClassName);

      processingEnv.getMessager().printMessage(Diagnostic.Kind.NOTE,
          "Successfully generated segment builder: " + qualifiedName);
    } catch (IOException | TemplateException e) {
      processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
          "Error generating segment builder for " + typeElement.getQualifiedName() + ": "
              + e.getMessage());
    }
  }

  private Map<String, Object> buildElementMetadata(Element e) {
    Map<String, Object> elementData = new HashMap<>();
    elementData.put("name", e.getSimpleName().toString());
    elementData.put("type", e.asType().toString());
    EdifactElement annotation = e.getAnnotation(EdifactElement.class);
    elementData.put("position", annotation.position());
    elementData.put("format", annotation.format().isEmpty() ? null : annotation.format());

    TypeMirror fieldType = e.asType();
    TypeElement fieldTypeElement = (TypeElement) types.asElement(fieldType);
    boolean isComponent = fieldTypeElement != null && hasEdifactElements(fieldTypeElement);
    elementData.put("isComponent", isComponent);

    if (isComponent) {
      elementData.put("componentType", fieldTypeElement.asType().toString());
      List<Map<String, Object>> componentElements = getEdifactElements(e);
      elementData.put("componentElements", componentElements);
    }

    return elementData;
  }

  private List<Map<String, Object>> buildSegmentMetadata(TypeElement typeElement) {
    List<Map<String, Object>> segments = new ArrayList<>();

    for (Element element : typeElement.getEnclosedElements()) {
      if (element.getKind() != ElementKind.FIELD) {
        continue;
      }

      EdifactSegment segment = element.getAnnotation(EdifactSegment.class);
      EdifactSegmentGroup segmentGroup = element.getAnnotation(EdifactSegmentGroup.class);

      if (segment == null && segmentGroup == null) {
        continue;
      }

      Map<String, Object> segmentData = new HashMap<>();
      segmentData.put("name", segment != null ? segment.name() : "");
      segmentData.put("fieldName", element.getSimpleName().toString());
      segmentData.put("fieldType", element.asType().toString());

      boolean isArray = element.asType() instanceof ArrayType;
      boolean isGroup =
          segmentGroup != null || ClassUtil.isCollectionOrArrayType(processingEnv,
              element.asType());

      segmentData.put("isGroup", isGroup);
      segmentData.put("isArray", isArray);
      segmentData.put("isCollection",
          ClassUtil.isCollectionOrArrayType(processingEnv, element.asType()) && !isArray);
      segmentData.put("isCache", segment != null && segment.cache());

      TypeMirror elementType = element.asType();
      if (isArray) {
        elementType = ((ArrayType) element.asType()).getComponentType();
      } else if (ClassUtil.isCollectionOrArrayType(processingEnv, element.asType())) {
        elementType = ((DeclaredType) element.asType()).getTypeArguments().getFirst();
      }

      segmentData.put("elementType", elementType.toString());
      segmentData.put("elements", getEdifactElements(element));

      try {
        segmentData.put("builderType", getBuilderType(element.asType(), isGroup, element));
      } catch (Exception e) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR,
            "getBuilderType error for field: " + element.getSimpleName() + ", type: "
                + element.asType());
      }

      segments.add(segmentData);
    }
    return segments;
  }

  private boolean hasEdifactElements(TypeElement typeElement) {
    return typeElement.getEnclosedElements().stream()
        .anyMatch(e -> e.getKind() == ElementKind.FIELD
            && e.getAnnotation(EdifactElement.class) != null);
  }

  private String getBuilderType(TypeMirror type, boolean isGroup, Element fieldElement) {
    TypeMirror elementType = type;
    boolean isArray = type instanceof ArrayType;

    if (isArray) {
      elementType = ((ArrayType) type).getComponentType();
    } else if (ClassUtil.isCollectionOrArrayType(processingEnv, type)) {
      elementType = ((DeclaredType) type).getTypeArguments().getFirst();
    }

    TypeElement typeElement = (TypeElement) types.asElement(elementType);
    if (typeElement != null) {
      if (isGroup) {
        return ClassUtil.getGeneratedName(processingEnv, typeElement) + "Builder";
      } else {
        EdifactSegment segment = fieldElement.getAnnotation(EdifactSegment.class);
        if (segment != null && hasEdifactElements(typeElement)) {
          return ClassUtil.getGeneratedName(processingEnv, typeElement)
              + "SegmentBuilder";
        }
      }
    }

    throw new IllegalArgumentException(
        "Unable to determine builder for type: " + elementType.toString());
  }

  private List<Map<String, Object>> getEdifactElements(Element field) {
    TypeMirror fieldType = field.asType();
    TypeMirror elementType = fieldType;

    if (fieldType instanceof ArrayType arrayType) {
      elementType = arrayType.getComponentType();
    } else if (ClassUtil.isCollectionOrArrayType(processingEnv, fieldType)) {
      elementType = ((DeclaredType) fieldType).getTypeArguments().getFirst();
    }

    TypeElement typeElement = (TypeElement) types.asElement(elementType);
    if (typeElement == null) {
      processingEnv.getMessager().printMessage(Diagnostic.Kind.WARNING,
          "TypeElement is null for field type: " + elementType);
      return Collections.emptyList();
    }

    return typeElement.getEnclosedElements().stream()
        .filter(e -> e.getKind() == ElementKind.FIELD
            && e.getAnnotation(EdifactElement.class) != null)
        .map(e -> {
          Map<String, Object> elementData = new HashMap<>();
          elementData.put("name", e.getSimpleName().toString());
          elementData.put("type", e.asType().toString());
          EdifactElement element = e.getAnnotation(EdifactElement.class);
          elementData.put("position", element.position());
          elementData.put("format", element.format().isEmpty() ? null : element.format());
          return elementData;
        })
        .sorted(Comparator.comparing(e -> (Integer) e.get("position")))
        .collect(Collectors.toList());
  }
}
