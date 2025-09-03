package com.enjingames.processors;

import com.enjingames.Constants;
import com.enjingames.FreemarkerConfigFacade;
import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.generators.BuilderRegistryGenerator;
import com.enjingames.generators.BuilderRegistryGeneratorImpl;
import com.enjingames.generators.EdifactBuilderGenerator;
import com.enjingames.generators.Generator;
import com.enjingames.generators.SchemaGeneratorImpl;
import com.enjingames.generators.SerializerGeneratorImpl;
import com.enjingames.generators.SpiGenerator;
import com.enjingames.generators.SpiGeneratorImpl;
import com.enjingames.utils.ClassUtil;
import com.enjingames.utils.ModelsMapUtil;
import com.enjingames.validators.ModelValidator;
import com.enjingames.validators.ModelValidatorImpl;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;

/**
 * Annotation processor for generating code based on {@link EdifactMessage} annotation.
 * <p>
 * It validates models, triggers schema, builder, and serializer generation, and generates SPI
 * registration for integration with the compiler.
 * </p>
 * Supports Java source version {@link SourceVersion#RELEASE_21}.
 */
@SupportedAnnotationTypes("com.enjingames.edifact.annotations.*")
@SupportedSourceVersion(SourceVersion.RELEASE_21)
public class EdifactProcessor extends AbstractProcessor {

  private Messager messager;
  private FreemarkerConfigFacade freemarkerConfig;

  private BuilderRegistryGenerator builderRegistryGenerator;
  private ModelValidator modelValidator;
  private Generator[] generators;
  private List<Map<String, String>> modelMappings = new ArrayList<>();
  private boolean isBuilderRegistryGenerated = false;

  /**
   * Creates a new instance of {@code EdifactProcessor}.
   */
  public EdifactProcessor() {
    // No initialization required
  }

  /**
   * Initializes the processor: sets up FreeMarker, initializes generators, reads compiler
   * options, generates SPI, and creates the validator.
   *
   * @param processingEnv processing environment provided by the annotation processing framework
   */
  @Override
  public synchronized void init(ProcessingEnvironment processingEnv) {
    super.init(processingEnv);
    this.messager = processingEnv.getMessager();

    initializeFreemarker();

    initializeGenerators(processingEnv);

    Filer filer = processingEnv.getFiler();

    generateProcessorSpi(filer, messager);

    builderRegistryGenerator = new BuilderRegistryGeneratorImpl(filer, messager,
        freemarkerConfig);
    modelValidator = new ModelValidatorImpl(processingEnv);
  }

  /**
   * Initializes FreeMarker template engine configuration.
   */
  private void initializeFreemarker() {
    try {
      freemarkerConfig = new FreemarkerConfigFacade();
    } catch (Exception e) {
      messager.printMessage(Diagnostic.Kind.ERROR,
          "Failed to initialize FreeMarker: " + e.getMessage());
    }
  }

  /**
   * Initializes the array of generators used for code generation.
   *
   * @param processingEnv processing environment
   */
  private void initializeGenerators(ProcessingEnvironment processingEnv) {
    generators = new Generator[]{
        new SchemaGeneratorImpl(freemarkerConfig, processingEnv),
        new EdifactBuilderGenerator(freemarkerConfig, processingEnv),
        new SerializerGeneratorImpl(freemarkerConfig, processingEnv)
    };
  }

  /**
   * Generates the SPI file to register this annotation processor.
   *
   * @param filer    filer to create resource files
   * @param messager messager to report status
   */
  private void generateProcessorSpi(Filer filer, Messager messager) {
    SpiGenerator spiGenerator = new SpiGeneratorImpl(filer, messager);
    spiGenerator.generateProcessorSpi();
  }

  /**
   * Processes elements annotated with {@link EdifactMessage}.
   *
   * @param annotations the annotations to be processed
   * @param roundEnv    environment for this round of processing
   * @return true if annotations are claimed by this processor
   */
  @Override
  public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
    messager.printMessage(Diagnostic.Kind.NOTE, "EdifactProcessor invoked");

    Set<TypeElement> changedClasses = new HashSet<>();

    for (TypeElement annotation : annotations) {
      Set<? extends Element> annotatedElements = roundEnv.getElementsAnnotatedWith(annotation);

      for (Element element : annotatedElements) {
        Element enclosingElement = element.getEnclosingElement();

        if (enclosingElement.getKind() == ElementKind.CLASS) {
          TypeElement classElement = (TypeElement) enclosingElement;
          changedClasses.add(classElement);
        }
      }
    }

    boolean hasMessage = changedClasses
        .stream()
        .anyMatch(element -> element.getAnnotation(EdifactMessage.class) != null);

    if (hasMessage) {

      Set<TypeElement> messageTypes = changedClasses
          .stream()
          .filter(c -> c.getAnnotation(EdifactMessage.class) != null)
          .collect(Collectors.toSet());

      for (var type : messageTypes) {
        generate(type);
      }

    } else {

      Set<String> roots = changedClasses.stream()
          .map(rootType ->
              ModelsMapUtil
                  .findRoots(processingEnv.getFiler(),
                      ClassUtil.getQualifiedName(rootType),
                      messager)
          )
          .flatMap(Collection::stream).collect(Collectors.toSet());

      if (!roots.isEmpty()) {
        for (String rootName : roots) {
          TypeElement root = processingEnv.getElementUtils().getTypeElement(rootName);
          generate(root);
        }
      }
    }

    if (roundEnv.processingOver()) {
      for (Generator generator : generators) {
        generator.complete();
      }
    }

    if (!isBuilderRegistryGenerated) {
      // Generate registry of builders after processing all models
      builderRegistryGenerator.generateBuilderRegistry(modelMappings);
      isBuilderRegistryGenerated = true;
    }

    return true;
  }

  private void generate(TypeElement typeElement) {

    if (!modelValidator.validate(typeElement)) {
      throw new RuntimeException("Validation failed");
    }

    try {
      messager.printMessage(Diagnostic.Kind.NOTE,
          "Processing root class: " + typeElement.getQualifiedName());

      // Generate code using all registered generators
      for (Generator generator : generators) {
        generator.handle(typeElement);
      }

      modelMappings.add(Map.of(
          Constants.MODEL_TYPE, ClassUtil.getQualifiedName(typeElement),
          Constants.BUILDER_TYPE, ClassUtil.getGeneratedName(processingEnv, typeElement)
      ));

    } catch (Exception e) {
      messager.printMessage(Diagnostic.Kind.ERROR,
          "Failed to process class " + typeElement + ": " + e.getMessage());
    }

  }
}
