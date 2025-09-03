package com.enjingames.edifact.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark a field as an EDIFACT message element.
 * <p>
 * Specifies metadata such as element name, format, and position within the segment or component.
 * </p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface EdifactElement {

  /**
   * The name of the EDIFACT element. Defaults to empty string, meaning the name can be derived
   * from the field name.
   *
   * @return element name
   */
  String name() default "";

  /**
   * The format pattern for this element's value, e.g. for dates or numbers. Defaults to empty
   * string if no special format is needed.
   *
   * @return format pattern
   */
  String format() default "";

  /**
   * The position index of this element within the segment or component. This is mandatory and
   * defines the order of the element.
   *
   * @return position of the element (starting from 0)
   */
  int position();
}
