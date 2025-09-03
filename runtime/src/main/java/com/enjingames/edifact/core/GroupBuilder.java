package com.enjingames.edifact.core;

/**
 * Represents a builder for EDIFACT groups, which may contain nested segments or other groups.
 * Extends the generic {@link Builder} interface with methods specific to group-level structures.
 *
 * @param <T> the type of the builder itself (for fluent API support)
 * @param <R> the result type produced by this builder
 */
public interface GroupBuilder<T extends Builder<?, R>, R> extends Builder<T, R> {

  /**
   * Returns the parent group builder in the hierarchy, if any.
   *
   * @return the parent {@code GroupBuilder}, or {@code null} if this is the root group
   */
  GroupBuilder<? extends GroupBuilder<?, ?>, ?> getParent();

  /**
   * Returns the schema definition that this group builder is based on.
   *
   * @return the {@link Schema} for this group
   */
  Schema getSchema();

  /**
   * Returns the index of the segment handler that should consume a segment with the given hash.
   * <p>
   * This is typically used during deserialization to resolve which sub-builder should process a
   * segment.
   * </p>
   *
   * @param hash the precomputed hash of the segment name
   * @return the index of the appropriate handler in the schema, or -1 if none match
   */
  int getConsumeIndex(int hash);
}
