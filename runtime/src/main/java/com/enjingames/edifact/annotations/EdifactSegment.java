package com.enjingames.edifact.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark a class or field as an EDIFACT segment.
 * <p>
 * When applied to a class, it indicates that the class represents a segment in the EDIFACT message.
 * When applied to a field, it indicates that the field corresponds to a segment instance.
 * </p>
 *
 * <p><b>Attributes:</b></p>
 * <ul>
 *   <li>{@code name} - The segment tag/name as defined in the EDIFACT standard.</li>
 *   <li>{@code description} - Optional descriptive text about the segment.</li>
 *   <li>{@code cache} - Whether this segment should be cached for performance optimization.
 *   Defaults to false.</li>
 * </ul>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface EdifactSegment {

  /**
   * The segment tag/name as defined in the EDIFACT standard.
   *
   * @return the segment tag/name
   */
  String name();

  /**
   * Optional description of the segment.
   *
   * @return the segment description
   */
  String description() default "";

  /**
   * Flag indicating if the segment should be cached.
   *
   * @return {@code true} if the segment should be cached, {@code false} otherwise
   */
  boolean cache() default false;
}
