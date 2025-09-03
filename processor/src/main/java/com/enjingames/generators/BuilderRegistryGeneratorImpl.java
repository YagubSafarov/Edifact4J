package com.enjingames.generators;

import com.enjingames.Constants;
import com.enjingames.FreemarkerConfigFacade;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.tools.Diagnostic;
import javax.tools.FileObject;
import javax.tools.JavaFileObject;
import javax.tools.StandardLocation;

/**
 * Generates the EdifactBuilderRegistry Java class and its corresponding SPI file. This
 * implementation uses Freemarker templates for code generation.
 */
public class BuilderRegistryGeneratorImpl implements BuilderRegistryGenerator {

  private final Filer filer;
  private final Messager messager;
  private final FreemarkerConfigFacade freemarkerConfig;

  /**
   * Constructs the generator with required tools.
   *
   * @param filer            The filer used to create source and resource files.
   * @param messager         The messager used for compiler messages.
   * @param freemarkerConfig The Freemarker configuration for template processing.
   */
  public BuilderRegistryGeneratorImpl(Filer filer, Messager messager,
                                      FreemarkerConfigFacade freemarkerConfig) {
    this.filer = filer;
    this.messager = messager;
    this.freemarkerConfig = freemarkerConfig;
  }

  /**
   * Generates the builder registry class and its SPI declaration file.
   *
   * @param modelMappings List of model mapping data to be passed to the template.
   */
  @Override
  public void generateBuilderRegistry(List<Map<String, String>> modelMappings) {
    if (modelMappings.isEmpty()) {
      return;
    }

    String packageName = Constants.BUILDER_REGISTRY_PACKAGE;
    String registryClassName = packageName + "." + Constants.REGISTRY_CLASS_SUFFIX;

    Map<String, Object> templateData = prepareTemplateData(packageName, modelMappings);

    generateJavaSourceFile(registryClassName, templateData);
    generateServiceProviderFile(registryClassName);
  }

  /**
   * Prepares the data model to be passed to the Freemarker template.
   *
   * @param packageName   Target package name.
   * @param modelMappings Mappings of model names and their builder providers.
   * @return Map of template data.
   */
  private Map<String, Object> prepareTemplateData(String packageName,
                                                  List<Map<String, String>> modelMappings) {
    Map<String, Object> templateData = new HashMap<>();
    templateData.put("packageName", packageName);
    templateData.put("modelMappings", modelMappings);
    return templateData;
  }

  /**
   * Generates the Java source file for the EdifactBuilderRegistry using Freemarker.
   *
   * @param className    Full class name to generate.
   * @param templateData Data to inject into the template.
   */
  private void generateJavaSourceFile(String className, Map<String, Object> templateData) {
    try {
      Template template = freemarkerConfig.getTemplate("BuilderProviderTemplate.ftl");
      JavaFileObject sourceFile = filer.createSourceFile(className);
      try (Writer writer = sourceFile.openWriter()) {
        template.process(templateData, writer);
      }
      messager.printMessage(Diagnostic.Kind.NOTE,
          "Successfully generated class: " + className);
    } catch (IOException | TemplateException e) {
      messager.printMessage(Diagnostic.Kind.ERROR,
          "Failed to generate EdifactBuilderRegistry: " + e.getMessage());
    }
  }

  /**
   * Generates the SPI file required for EdifactBuilderProvider discovery.
   *
   * @param registryClassName Full class name of the generated registry.
   */
  private void generateServiceProviderFile(String registryClassName) {
    try {
      FileObject serviceFile = filer.createResource(
          StandardLocation.CLASS_OUTPUT,
          "",
          Constants.PROVIDER_SPI_PATH
      );
      try (Writer writer = serviceFile.openWriter()) {
        writer.write(registryClassName);
        writer.write("\n");
      }
      messager.printMessage(Diagnostic.Kind.NOTE,
          "Successfully generated SPI for EdifactBuilderProvider");
    } catch (IOException e) {
      messager.printMessage(Diagnostic.Kind.ERROR,
          "Failed to generate SPI for EdifactBuilderProvider: " + e.getMessage());
    }
  }
}
