package com.enjingames.misc;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * A container class that manages a mapping between model names and their corresponding metadata.
 * <p>
 * Each model is represented by a {@link ModelMeta} object, which holds additional
 * information (such as a set of root elements). This class ensures that a model
 * entry exists before adding or retrieving its data.
 * </p>
 *
 * <p>Example usage:</p>
 * <pre>
 *     ModelsMap modelsMap = new ModelsMap();
 *     modelsMap.addRoot("CarModel", "EngineRoot");
 *     Set&lt;String&gt; roots = modelsMap.getRoots("CarModel");
 * </pre>
 */
public class ModelsMap implements Serializable {

  /**
   * Default constructor for ModelsMap.
   */
  public ModelsMap() {
    // Default constructor
  }

  /** Internal map storing model names as keys and their metadata as values. */
  private Map<String, ModelMeta> map = new HashMap<>();

  /**
   * Returns the internal map of models and their metadata.
   *
   * @return a map containing model names and {@link ModelMeta} objects
   */
  public Map<String, ModelMeta> getMap() {
    return map;
  }

  /**
   * Replaces the internal map with the given one.
   *
   * @param map a map of model names to {@link ModelMeta} objects
   */
  public void setMap(Map<String, ModelMeta> map) {
    this.map = map;
  }

  /**
   * Ensures that the given model exists in the map.
   * If it does not exist, a new {@link ModelMeta} instance is created and added.
   *
   * @param model the name of the model
   */
  private void checkModel(String model) {
    map.computeIfAbsent(model, k -> new ModelMeta());
  }

  /**
   * Adds a root entry to the given model.
   * If the model does not exist in the map, it will be created.
   *
   * @param model the name of the model
   * @param root  the root to associate with this model
   */
  public void addRoot(String model, String root) {
    checkModel(model);
    map.get(model).getRoots().add(root);
  }

  /**
   * Retrieves all roots associated with the given model.
   *
   * @param model the name of the model
   * @return a set of root strings, or {@code null} if the model is not present
   */
  public Set<String> getRoots(String model) {
    if (map.containsKey(model)) {
      return map.get(model).getRoots();
    }
    return null;
  }
}
