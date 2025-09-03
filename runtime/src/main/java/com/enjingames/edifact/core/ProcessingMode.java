package com.enjingames.edifact.core;

/**
 * Enumeration of EDIFACT processing modes.
 * <p>
 * Indicates whether the current operation in the EDIFACT converter is
 * performing serialization (converting an object model into an EDIFACT
 * message) or deserialization (parsing an EDIFACT message into an object model).
 * </p>
 */
public enum ProcessingMode {

    /**
     * Serialization mode — converting Java objects into EDIFACT message format.
     */
    SERIALIZATION,

    /**
     * Deserialization mode — parsing EDIFACT message format into Java objects.
     */
    DESERIALIZATION
}
