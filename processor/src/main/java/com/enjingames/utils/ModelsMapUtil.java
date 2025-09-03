package com.enjingames.utils;

import com.enjingames.Constants;
import com.enjingames.misc.ModelsMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.Writer;
import java.util.Objects;
import java.util.Set;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.tools.Diagnostic.Kind;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

/**
 * Utility class for working with {@link ModelsMap} in the context of annotation processing.
 */
public class ModelsMapUtil {

  /**
   * Private default constructor to prevent instantiation of this utility class.
   */
  private ModelsMapUtil() {
    // Prevent instantiation
  }

  /**
   * Saves the given {@link ModelsMap} to the file
   * in the class output location. The file is created only once per annotation
   * processing round.
   *
   * @param filer        the annotation processing filer used to create resources
   * @param objectMapper the Jackson {@link ObjectMapper} for serialization
   * @param modelsMap    the {@link ModelsMap} to save
   * @throws IOException if an I/O error occurs while writing to the file
   */
  public static void save(Filer filer, ObjectMapper objectMapper, ModelsMap modelsMap)
      throws IOException {

    FileObject fileObject = filer.createResource(
        StandardLocation.CLASS_OUTPUT,
        "",
        Constants.MODELS_DATA_FILE_PATH
    );

    try (Writer writer = fileObject.openWriter()) {
      objectMapper.writeValue(writer, modelsMap);
    }
  }

  /**
   * Reads the {@link ModelsMap} from the {@code models_map.txt} file
   * in the class output location.
   *
   * @param filer        the annotation processing filer used to access resources
   * @param objectMapper the Jackson {@link ObjectMapper} for deserialization
   * @return the loaded {@link ModelsMap}, or a new empty instance if reading fails
   */
  public static ModelsMap readModelMaps(Filer filer, ObjectMapper objectMapper) {
    try {
      FileObject fileObject = filer
          .getResource(StandardLocation.CLASS_OUTPUT,
              "",
              Constants.MODELS_DATA_FILE_PATH);
      return objectMapper.readValue(fileObject.openInputStream(), ModelsMap.class);
    } catch (IOException ignored) {
      return new ModelsMap();
    }
  }

  /**
   * Finds all roots associated with the given model from the persisted {@link ModelsMap}.
   *
   * @param filer    the annotation processing filer used to access resources
   * @param model    the model name to look up
   * @param messager the {@link Messager} used to report messages during processing
   * @return a set of root strings for the given model; an empty set if none are found
   */
  public static Set<String> findRoots(Filer filer, String model, Messager messager) {
    try {
      FileObject fileObject = filer
          .getResource(StandardLocation.CLASS_OUTPUT,
              "",
              Constants.MODELS_DATA_FILE_PATH);

      ObjectMapper objectMapper = new ObjectMapper();
      ModelsMap modelsMap = objectMapper
          .readValue(fileObject.openInputStream(), ModelsMap.class);

      Set<String> roots = modelsMap.getRoots(model);
      return Objects.requireNonNullElseGet(roots, Set::of);
    } catch (IOException e) {
      messager.printMessage(
          Kind.NOTE,
          "❌ Error while reading models_map.txt: " + e.getMessage()
      );
    }
    return Set.of();
  }
}
