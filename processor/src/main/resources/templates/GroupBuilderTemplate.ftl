package ${packageName};

import com.enjingames.edifact.annotations.EdifactSegment;
import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.edifact.core.*;
import com.enjingames.edifact.utils.CharUtils;
import ${modelType};

import java.text.ParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Group builder implementation for EDIFACT group or message {@code ${className}}.
 *
 * <p>This builder manages child segment builders, collections of repeated segments,
 * and builds the corresponding model instance of type {@code ${modelClass}}.</p>
 *
 * <p>If this builder is a root message builder, it also implements {@link SegmentHandler}
 * to receive and handle incoming segments directly.</p>
 */
public class ${className} extends AbstractGroupBuilder<${className}, ${modelClass}> 
    <#if isRoot>implements SegmentHandler</#if> {

  /** Queue of builders processing segments or groups in order. */
  private LinkedList<Builder<?, ?>> builderQueue = new LinkedList<>();

  /** List of child segment or group builders composing this group. */
  private List<Builder<? extends Builder<?, ?>, ?>> segmentBuilders = new ArrayList<>();

  /** Map of collection builders indexed by segment position for repeated segments or groups. */
  private Map<Integer, LinkedList<Object>> collectionBuilders = new HashMap<>();

  /** Schema metadata describing the group structure and segments. */
  private ${schemaClass} schema = new ${schemaClass}();

  <#if isRoot>
  /** Document-level schema for matching incoming segments to handlers (root only). */
  private ${documentSchemaClass} documentSchema = new ${documentSchemaClass}();

  /** Optional preamble string preceding the message (root only). */
  private String preamble;

  /** Flag indicating whether the message has been fully processed (root only). */
  private boolean completed = false;
  </#if>

  /** The built model instance representing this group or message. */
  private ${modelClass} model;

  /**
   * Constructs a new group builder instance.
   *
   * @param parent the parent group builder, or null if this is a root builder
   */
  public ${className}(<#if !isRoot>GroupBuilder<? extends GroupBuilder<?, ?>, ?> parent</#if>) {
    super(<#if !isRoot>parent<#else>null</#if>);
    initializeBuilders();
  }

  /**
   * Initializes child builders for each segment or group defined in the schema.
   * Also sets up collection builders for repeated segments/groups.
   */
  private void initializeBuilders() {
    builderQueue.addLast(this);

    List<SegmentInfo> segments = getSchema().getSegmentInfoList();

    <#list segments as segment>
      <#if segment.isCollection || segment.isArray>
    collectionBuilders.put(${segment_index}, new LinkedList<>());
      </#if>
      <#if segment.isGroup>
    segmentBuilders.add(new ${segment.builderType}(this));
      <#else>
    segmentBuilders.add(new ${segment.builderType}(this, segments.get(${segment_index}).getElements()));
      </#if>
    </#list>
  }

  @Override
  protected Map<Integer, LinkedList<Object>> getCollectionBuilderValueMap() {
    return collectionBuilders;
  }

  @Override
  protected LinkedList<Builder<?, ?>> getBuilderQueue() {
    return builderQueue;
  }

  @Override
  protected List<Builder<? extends Builder<?, ?>, ?>> getSegmentBuilders() {
    return segmentBuilders;
  }

  /**
   * Returns the map of collection builders handling repeated segments/groups.
   *
   * @return map of collection builders by segment index
   */
  protected Map<Integer, LinkedList<Object>> getCollectionBuilders() {
    return collectionBuilders;
  }

  @Override
  public Schema getSchema() {
    return schema;
  }

  /**
   * Returns the fully built model object after processing all segments/groups.
   * Initializes the model on first call, assembling all child segments/groups
   * and collections into the final model structure.
   *
   * @return the built model instance
   */
  @Override
  public ${modelClass} getBuildResult() {
    if (model == null && getCurrentHandledIndex() >= 0) {
      model = new ${modelClass}();
      <#if hasPreamble>
      model.setPreamble(preamble);
      </#if>

      <#list segments as segment>
        <#if segment.isArray>
      if (collectionBuilders.containsKey(${segment_index})) {
        model.set${segment.fieldName?cap_first}(
            collectionBuilders.get(${segment_index}).stream()
                .map(b -> (${segment.elementType}) b)
                .toArray(${segment.elementType}[]::new));
      }
        <#elseif segment.isCollection>
      if (collectionBuilders.containsKey(${segment_index})) {
        model.set${segment.fieldName?cap_first}(
            collectionBuilders.get(${segment_index}).stream()
                .map(b -> (${segment.elementType}) b)
                .toList());
      }
        <#else>
      model.set${segment.fieldName?cap_first}(
          (${segment.fieldType}) segmentBuilders.get(${segment_index}).getBuildResult());
        </#if>
      </#list>
    }
    return model;
  }

  <#if isRoot>
  /**
   * Handles an incoming EDIFACT segment.
   * Matches segment tag using the document schema and processes it,
   * or signals an error if the segment is unexpected or if processing is completed.
   *
   * @param segmentView the segment view representing the received segment
   * @param context the EDIFACT processing context
   * @param service the EDIFACT service for lookup and conversion
   */
  @Override
  public void onSegment(SegmentView segmentView, EdifactContext context, EdifactService service)
      throws ParseException {
    int tagHash = CharUtils.encode3(segmentView.getTag());
    int documentIndex = documentSchema.findNextMatchIndexed(tagHash, 0);

    if (documentIndex < 0) {
      context.segmentNotExist(segmentView.getTag());
    } else {
      if (completed) {
        context.segmentNotExist(segmentView.getTag());
      } else if (handle(segmentView, context, service)) {
        completed = true;
      }
    }
  }

  /**
   * Prepares the builder to start deserialization by resetting state.
   */
  @Override
  public void preDeserialize() {
    reset();
    completed = false;
  }

  /**
   * Finalizes deserialization by completing the builder and marking processing as done.
   */
  @Override
  public void postDeserialize() {
    complete();
    completed = true;
  }

  /**
   * Sets the preamble string for the message.
   *
   * @param preamble the preamble text
   */
  @Override
  public void setPreamble(CharSequence preamble) {
    this.preamble = preamble.toString();
  }

  /**
   * Returns the result of the builder after deserialization.
   *
   * @return the built message model object
   */
  @Override
  public Object getResult() {
    return getBuildResult();
  }

  /**
   * Creates a new instance of this builder (root).
   *
   * @param parent the parent builder, ignored for root
   * @return a new builder instance
   */
  @Override
  public ${className} newBuilderInstance(Builder<? extends Builder<?, ?>, ?> parent) {
    return new ${className}();
  }

  <#else>
  /**
   * Creates a new instance of this group builder (non-root).
   *
   * @param parent the parent group builder
   * @return a new builder instance linked to the given parent
   */
  @Override
  public ${className} newBuilderInstance(Builder<? extends Builder<?, ?>, ?> parent) {
    return new ${className}((GroupBuilder<? extends GroupBuilder<?, ?>, ?>) parent);
  }
  </#if>

  /**
   * Finalizes the building process for this group builder.
   * Completes any active child builders and prepares the model for retrieval.
   */
  @Override
  public void complete() {
    super.complete();
  }

  /**
   * Resets the builder and clears the built model.
   */
  @Override
  public void reset() {
    super.reset();
    model = null;
  }
}
