package com.enjingames.misc;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents metadata for a single model.
 * <p>
 * Currently, a model's metadata consists of a collection of root identifiers.
 * These roots can be used to describe entry points, primary nodes, or other
 * root-level elements associated with the model.
 * </p>
 *
 * <p>Example usage:</p>
 * <pre>
 *     ModelMeta meta = new ModelMeta();
 *     meta.getRoots().add("Root1");
 *     meta.getRoots().add("Root2");
 *
 *     for (String root : meta.getRoots()) {
 *         System.out.println(root);
 *     }
 * </pre>
 */
public class ModelMeta implements Serializable {

  /**
   * Default constructor for ModelMeta.
   */
  public ModelMeta() {
    // Default constructor
  }

  /** A set of root identifiers associated with this model. */
  private Set<String> roots = new HashSet<>();

  /**
   * Returns the set of root identifiers for this model.
   *
   * @return a set of root strings (never {@code null})
   */
  public Set<String> getRoots() {
    return roots;
  }

  /**
   * Replaces the set of root identifiers with the given set.
   *
   * @param roots a set of root strings (must not be {@code null})
   */
  public void setRoots(Set<String> roots) {
    this.roots = roots;
  }
}
