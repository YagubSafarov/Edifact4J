package com.enjingames.edifact.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark a class as an EDIFACT message.
 * <p>
 * Used to designate the root type representing an EDIFACT message.
 * </p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EdifactMessage {

  /**
   * The name of the EDIFACT message. If not specified, the class name may be used as default.
   *
   * @return message name
   */
  String name() default "";
}
