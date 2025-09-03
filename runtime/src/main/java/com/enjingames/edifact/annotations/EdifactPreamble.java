package com.enjingames.edifact.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark a field as the EDIFACT message preamble.
 * <p>
 * The preamble typically contains header information preceding the actual EDIFACT segments. This
 * field is expected to be of type String.
 * </p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface EdifactPreamble {

}
