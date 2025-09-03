package com.enjingames.edifact.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark a class or field as an EDIFACT segment group.
 * <p>
 * A segment group represents a logical grouping of EDIFACT segments that are processed together
 * within a message.
 * </p>
 *
 * <p><b>Attributes:</b></p>
 * <ul>
 *   <li><code>description</code> - Optional descriptive text about the segment group.</li>
 * </ul>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface EdifactSegmentGroup {

  /**
   * Optional description of the segment group.
   *
   * @return the description text for the segment group
   */
  String description() default "";
}
