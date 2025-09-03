package com.enjingames.edifact;

import com.enjingames.edifact.core.EdifactBuilderProvider;
import com.enjingames.edifact.core.EdifactContext;
import com.enjingames.edifact.core.EdifactDeserializeResult;
import com.enjingames.edifact.core.EdifactParameters;
import com.enjingames.edifact.core.EdifactReader;
import com.enjingames.edifact.core.EdifactService;
import com.enjingames.edifact.core.EdifactServiceImpl;
import com.enjingames.edifact.core.ProcessingMode;
import com.enjingames.edifact.core.SegmentHandler;
import com.enjingames.edifact.core.SerializerBase;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.text.ParseException;
import java.util.Map;
import java.util.ServiceLoader;

/**
 * Main entry point for EDIFACT serialization and deserialization. Manages SegmentHandlers and
 * Serializers for mapping EDIFACT messages to Java objects and back.
 */
public class EdifactMapper {

  private final Map<Class<?>, SegmentHandler> segmentHandlers;
  private final Map<Class<?>, SerializerBase<?>> serializerMap;
  private final EdifactService edifactService;
  private final EdifactReader edifactReader;

  /**
   * Constructs a new EdifactMapper with custom buffer size, EdifactService, and builder
   * provider.
   *
   * @param bufferSize      buffer size for reading
   * @param edifactService  service for conversion logic
   * @param builderProvider provider of segment handlers and serializers
   */
  private EdifactMapper(int bufferSize, EdifactService edifactService,
                        EdifactBuilderProvider builderProvider) {
    this.edifactService = edifactService;
    this.edifactReader = new EdifactReader(bufferSize, edifactService);
    this.segmentHandlers = builderProvider.getBuilderMappings();
    this.serializerMap = builderProvider.getSerializers();
  }

  /**
   * Constructs an EdifactMapper with the given buffer size and EDIFACT service.
   *
   * @param bufferSize     the size of the buffer used by the reader
   * @param edifactService the EDIFACT service providing converters and utilities
   * @return a new {@link EdifactMapper} instance
   */
  public static EdifactMapper create(int bufferSize, EdifactService edifactService) {
    EdifactBuilderProvider provider = loadBuilderProvider();
    return new EdifactMapper(bufferSize, edifactService, provider);
  }

  /**
   * Constructs an EdifactMapper with the given EDIFACT service and a default buffer size of 65536.
   *
   * @param edifactService the EDIFACT service providing converters and utilities
   * @return a new {@link EdifactMapper} instance
   */
  public static EdifactMapper create(EdifactService edifactService) {
    return create(65536, edifactService);
  }

  /**
   * Constructs an EdifactMapper with the default buffer size of 65536 and
   * the default EdifactService implementation.
   *
   * @return a new {@link EdifactMapper} instance
   */
  public static EdifactMapper create() {
    return create(new EdifactServiceImpl());
  }

  /**
   * Loads the EdifactBuilderProvider using the ServiceLoader mechanism.
   *
   * @return first available EdifactBuilderProvider implementation
   * @throws IllegalStateException if none found
   */
  private static EdifactBuilderProvider loadBuilderProvider() {
    ServiceLoader<EdifactBuilderProvider> loader = ServiceLoader.load(
        EdifactBuilderProvider.class);

    if (loader.findFirst().isPresent()) {
      return loader.findFirst().get();
    }

    throw new IllegalStateException(
        "No EdifactBuilderProvider found. Ensure "
            + "META-INF/services/com.enjingames.edifact.core.EdifactBuilderProvider"
            + " is configured."
    );
  }

  /**
   * Deserializes an EDIFACT message string into a Java object.
   *
   * @param edifact the EDIFACT message as String
   * @param clazz   the class to deserialize into
   * @param <T>     target type
   * @return deserialized Java object
   * @throws IOException    if an I/O error occurs during parsing
   * @throws ParseException if the EDIFACT message cannot be parsed
   */
  public <T> T deserialize(String edifact, Class<T> clazz)
      throws IOException, ParseException {
    SegmentHandler messageBuilder = segmentHandlers.get(clazz);
    if (messageBuilder == null) {
      throw new RuntimeException("No handler found for class " + clazz.getName());
    }

    try (Reader reader = new StringReader(edifact)) {
      this.edifactReader.parse(reader, messageBuilder);
    }

    return (T) messageBuilder.getResult();
  }

  /**
   * Deserializes EDIFACT data from a Reader into a Java object with context.
   *
   * @param reader Reader with EDIFACT data
   * @param clazz  target class
   * @param <T>    target type
   * @return EdifactDeserializeResult holding context and result object
   * @throws IOException    if an I/O error occurs during parsing
   * @throws ParseException if the EDIFACT message cannot be parsed
   */
  public <T> EdifactDeserializeResult<T> deserialize(Reader reader, Class<T> clazz)
      throws IOException, ParseException {
    SegmentHandler messageBuilder = segmentHandlers.get(clazz);
    if (messageBuilder == null) {
      throw new RuntimeException("No handler found for class " + clazz.getName());
    }
    EdifactContext context = this.edifactReader.parse(reader, messageBuilder);
    return new EdifactDeserializeResult<>(context, (T) messageBuilder.getResult());
  }

  /**
   * Deserializes an EDIFACT message string into a Java object, returning also parse context.
   * Useful for debugging and detailed inspection.
   *
   * @param edifact EDIFACT message string
   * @param clazz   target class
   * @param <T>     target type
   * @return EdifactDeserializeResult holding context and result object
   * @throws IOException    if an I/O error occurs during parsing
   * @throws ParseException if the EDIFACT message cannot be parsed
   */
  public <T> EdifactDeserializeResult<T> deserializeDebug(String edifact, Class<T> clazz)
      throws IOException, ParseException {
    SegmentHandler messageBuilder = segmentHandlers.get(clazz);
    if (messageBuilder == null) {
      throw new RuntimeException("No handler found for class " + clazz.getName());
    }

    try (Reader reader = new StringReader(edifact)) {
      EdifactContext context = this.edifactReader.parse(reader, messageBuilder);
      return new EdifactDeserializeResult<>(context, (T) messageBuilder.getResult());
    }
  }

  /**
   * Serializes Java object into EDIFACT string with default parameters.
   *
   * @param data object to serialize
   * @param <T>  object type
   * @return EDIFACT formatted string
   * @throws IOException if an I/O error occurs during writing
   */
  public <T> String serializeToString(T data) throws IOException {
    StringBuilder builder = new StringBuilder();
    serialize(data, builder, new EdifactParameters());
    return builder.toString();
  }

  /**
   * Serializes Java object into EDIFACT string with custom parameters.
   *
   * @param data       object to serialize
   * @param parameters custom EDIFACT parameters
   * @param <T>        object type
   * @return EDIFACT formatted string
   * @throws IOException if an I/O error occurs during writing
   */
  public <T> String serializeToString(T data, EdifactParameters parameters) throws IOException {
    StringBuilder builder = new StringBuilder();
    serialize(data, builder, parameters);
    return builder.toString();
  }

  /**
   * Serializes Java object into EDIFACT format writing to Appendable with default parameters.
   *
   * @param data    object to serialize
   * @param builder Appendable output (e.g. StringBuilder, Writer)
   * @param <T>     object type
   * @throws IOException if an I/O error occurs during writing
   */
  public <T> void serialize(T data, Appendable builder) throws IOException {
    serialize(data, builder, new EdifactParameters());
  }

  /**
   * Serializes Java object into EDIFACT format writing to Appendable with custom parameters.
   *
   * @param data       object to serialize
   * @param builder    Appendable output (e.g. StringBuilder, Writer)
   * @param parameters custom EDIFACT parameters
   * @param <T>        object type
   * @throws IOException if an I/O error occurs during writing
   */
  @SuppressWarnings("unchecked")
  public <T> void serialize(T data, Appendable builder, EdifactParameters parameters)
      throws IOException {

    EdifactContext context = new EdifactContext(ProcessingMode.SERIALIZATION);
    context.setEdifactParameters(parameters);

    SerializerBase<T> serializer = (SerializerBase<T>) serializerMap.get(data.getClass());
    if (serializer == null) {
      throw new IllegalArgumentException(
          "No serializer found for class " + data.getClass().getName());
    }
    serializer.handle(context, edifactService, builder, data);
  }
}