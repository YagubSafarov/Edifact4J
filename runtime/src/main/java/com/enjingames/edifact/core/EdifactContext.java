package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Context class for EDIFACT processing that manages cached segments and tracks non-existent
 * segments.
 * <p>
 * Holds EDIFACT parameters, caches segments for reuse, and records segments that were not found
 * during processing.
 * </p>
 */
public class EdifactContext {

  /**
   * Cache for EDIFACT segments, indexed by segment tag.
   */
  private final Map<String, SegmentBlob> deserializationCache;

  /**
   * Cache for arbitrary objects related to EDIFACT processing, indexed by a custom key.
   */
  private final Map<String, Object> serializationCache;

  /**
   * List of segment tags that were marked as not existing during processing.
   */
  private final List<CharSequence> notExistSegments;

  private final ProcessingMode processingMode;

  /**
   * Parameters for EDIFACT parsing and serialization.
   */
  private EdifactParameters edifactParameters;

  /**
   * Creates a new EDIFACT processing context.
   * <p>
   * Initializes caches and storage for non-existent segments.
   * </p>
   * @param mode the processing mode to be used by this context
   */
  public EdifactContext(ProcessingMode mode) {
    deserializationCache = new HashMap<>();
    serializationCache = new HashMap<>();
    notExistSegments = new ArrayList<>();
    processingMode = mode;
  }

  /**
   * Returns the current EDIFACT processing mode.
   *
   * @return the processing mode
   */
  public ProcessingMode getProcessingMode() {
    return processingMode;
  }

  /**
   * Gets the EDIFACT parameters used for parsing and serialization.
   *
   * @return the EDIFACT parameters
   */
  public EdifactParameters getEdifactParameters() {
    return edifactParameters;
  }

  /**
   * Sets the EDIFACT parameters used for parsing and serialization.
   *
   * @param edifactParameters the EDIFACT parameters to set
   */
  public void setEdifactParameters(EdifactParameters edifactParameters) {
    this.edifactParameters = edifactParameters;
  }

  /**
   * Caches the given segment view for later retrieval by its tag.
   * <p>
   * If a segment with the same tag is already cached, it will be replaced.
   * </p>
   *
   * @param segmentView the segment view to cache (must not be {@code null})
   */
  public void addDeserializationCache(SegmentView segmentView) {
    SegmentBlob segmentBlob = new SegmentBlob(segmentView);
    deserializationCache.put(segmentBlob.getTag(), segmentBlob);
  }

  /**
   * Caches a segment object by associating it with a specified key.
   * <p>
   * If the given key already exists in the cache, its value will be replaced.
   * </p>
   *
   * @param key   the unique identifier for the cached object; must not be {@code null}
   * @param value the object to store; may be {@code null}
   */
  public void addSerializationCache(String key, Object value) {
    serializationCache.put(key, value);
  }

  /**
   * Records that a segment with the specified tag does not exist in the message.
   *
   * @param tag the tag of the non-existent segment (must not be {@code null})
   */
  public void segmentNotExist(CharSequence tag) {
    notExistSegments.add(tag);
  }

  /**
   * Returns a list of segment tags that were marked as not existing during processing.
   * <p>
   * The returned list is intentionally modifiable, allowing the caller to manipulate it
   * if needed.
   * </p>
   *
   * @return a modifiable list of non-existent segment tags
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP",
      justification = "The returned list is intentionally modifiable by the caller")
  public List<CharSequence> getNotExistSegments() {
    return notExistSegments;
  }

  /**
   * Retrieves a cached segment by its tag.
   *
   * @param tag the segment tag
   * @return the cached {@link SegmentBlob}, or {@code null} if not found
   */
  public SegmentBlob getFromDeserializationCache(String tag) {
    return deserializationCache.get(tag);
  }

  /**
   * Retrieves a cached object by its tag.
   *
   * @param key the cache key
   * @return the cached object, or {@code null} if not found
   */
  public Object getFromSerializationCache(String key) {
    return serializationCache.get(key);
  }
}
