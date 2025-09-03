package com.enjingames.edifact.core;

import com.enjingames.edifact.utils.CharUtils;
import java.text.ParseException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Abstract base class for group builders in EDIFACT parsing.
 *
 * @param <B> the builder type extending GroupBuilder
 * @param <T> the model type built by this group builder
 */
public abstract class AbstractGroupBuilder<B extends GroupBuilder<?, T>, T>
    implements GroupBuilder<B, T> {

  /**
   * The index of the currently handled segment, or -1 if none is being handled.
   */
  private int currentHandledIndex = -1;

  /**
   * Returns the queue of builders currently active. This queue manages which builder should
   * handle the next segment.
   *
   * @return a LinkedList of active builders
   */
  protected abstract LinkedList<Builder<?, ?>> getBuilderQueue();

  /**
   * Returns the list of segment builders that this group builder manages.
   *
   * @return list of segment builders
   */
  protected abstract List<Builder<? extends Builder<?, ?>, ?>> getSegmentBuilders();

  /**
   * Returns the list of segment metadata info.
   *
   * @return list of {@link SegmentInfo} objects for this group
   */
  protected List<SegmentInfo> getSegments() {
    return getSchema().getSegmentInfoList();
  }

  /**
   * Returns a map which holds collections of built objects for segments that represent
   * collections or arrays.
   *
   * @return map from segment index to a linked list of built segment instances
   */
  protected abstract Map<Integer, LinkedList<Object>> getCollectionBuilderValueMap();

  /**
   * The parent group builder, or null if this is the root group.
   */
  private GroupBuilder<? extends GroupBuilder<?, ?>, ?> parent;

  /**
   * Constructs a new group builder with a reference to its parent builder.
   *
   * @param parent the parent group builder; can be null for root groups
   */
  protected AbstractGroupBuilder(GroupBuilder<? extends GroupBuilder<?, ?>, ?> parent) {
    this.parent = parent;
  }

  /**
   * Sets or updates the parent group builder.
   *
   * @param parent the new parent group builder
   */
  public void setParent(GroupBuilder<? extends GroupBuilder<?, ?>, ?> parent) {
    this.parent = parent;
  }

  /**
   * Returns the index of the currently handled segment in this group.
   *
   * @return current handled segment index, or -1 if none handled yet
   */
  public int getCurrentHandledIndex() {
    return currentHandledIndex;
  }

  /**
   * Finds the index of the next segment to consume that matches the given tag hash. This search
   * respects the current handling state and collection/array segments.
   *
   * @param hash the encoded 3-character tag to match
   * @return the index of the matching segment or -1 if none found
   */
  public int getConsumeIndex(int hash) {
    boolean currentIsCollection = currentHandledIndex < 0
        ? getSegments().getFirst().isCollectionOrArray()
        : getSegments().get(currentHandledIndex).isCollectionOrArray();

    int startIndex =
        currentIsCollection ? Math.max(currentHandledIndex, 0) : currentHandledIndex + 1;
    int result = getSchema().findNextMatchIndexed(hash, startIndex);

    if (result < 0 && currentIsCollection) {
      result = getSchema().findNextMatchIndexed(hash, startIndex);
    }
    return result;
  }

  /**
   * Checks whether this group builder can consume a segment with the given tag hash. If yes,
   * updates the current handled index accordingly.
   *
   * @param hash the encoded 3-character tag to consume
   * @return true if can consume, false otherwise
   */
  private boolean canConsume(int hash) {
    int nextMatchIndex = getConsumeIndex(hash);
    if (nextMatchIndex < 0) {
      return false;
    } else {
      currentHandledIndex = nextMatchIndex;
      return true;
    }
  }

  /**
   * Checks recursively whether any parent group builder can consume a segment with the given tag
   * hash.
   *
   * @param hash the encoded 3-character tag to check
   * @return true if any parent can consume, false otherwise
   */
  private boolean parentsCanConsume(int hash) {
    int nextMatchIndex = -1;
    GroupBuilder<? extends GroupBuilder<?, ?>, ?> parentBuilder = getParent();
    while (nextMatchIndex < 0 && parentBuilder != null) {
      nextMatchIndex = parentBuilder.getConsumeIndex(hash);
      parentBuilder = parentBuilder.getParent();
    }
    return nextMatchIndex >= 0;
  }

  /**
   * Finalizes the building process for this group builder. If a segment is being handled,
   * completes the last builder in the queue and stores the result for collection/array segments.
   */
  public void complete() {
    if (currentHandledIndex < 0) {
      return;
    }

    if (getBuilderQueue().getLast() != this) {
      getBuilderQueue().getLast().complete();
      var segment = getSegments().get(currentHandledIndex);
      if (segment.isCollectionOrArray()) {
        addListBuilderValue(currentHandledIndex,
            getBuilderQueue().getLast().getBuildResult());
      }
    }
  }

  /**
   * Handles an incoming segment view by routing it to the appropriate segment builder, managing
   * the builder queue, caching if necessary, and maintaining state.
   *
   * @param segmentView the segment view to handle
   * @param context     the EDIFACT context
   * @param service     the EDIFACT service providing converters and utilities
   * @return true if handling is complete and parent should continue
   */
  @Override
  public boolean handle(SegmentView segmentView, EdifactContext context, EdifactService service)
      throws ParseException {

    if (getBuilderQueue().isEmpty()) {
      return true;
    }

    if (getBuilderQueue().getLast() != this) {
      if (!getBuilderQueue().getLast().handle(segmentView, context, service)) {
        return false;
      } else {
        var segment = getSegments().get(currentHandledIndex);
        if (segment.isCollectionOrArray()) {
          addListBuilderValue(currentHandledIndex,
              getBuilderQueue().getLast().getBuildResult());
          getBuilderQueue().getLast().reset();
        }
        getBuilderQueue().removeLast();
      }
    }

    int hash = CharUtils.encode3(segmentView.getTag());

    if (canConsume(hash)) {
      var segment = getSegments().get(currentHandledIndex);
      if (!segment.isGroup() && !segment.isCollectionOrArray() && segment.isRequireCaching()) {
        context.addDeserializationCache(segmentView);
        getSegmentBuilders().get(currentHandledIndex).handle(segmentView, context, service);
      } else if (segment.isCollectionOrArray()) {
        var builder = getSegmentBuilders().get(currentHandledIndex);
        if (!builder.handle(segmentView, context, service)) {
          if (getBuilderQueue().getLast() != builder) {
            getBuilderQueue().addLast(builder);
          }
        } else {
          getBuilderQueue().removeLast();
        }
      } else {
        var builder = getSegmentBuilders().get(currentHandledIndex);
        if (!builder.handle(segmentView, context, service)) {
          if (getBuilderQueue().getLast() != builder) {
            getBuilderQueue().addLast(builder);
          }
        } else {
          getBuilderQueue().removeLast();
        }
      }
      return false;
    } else {
      if (parentsCanConsume(hash)) {
        getBuilderQueue().removeLast();
        return true;
      }
      context.segmentNotExist(segmentView.getTag());
      return false;
    }
  }

  /**
   * Adds a built segment instance to the collection corresponding to the given segment index.
   * Initializes the collection if not present.
   *
   * @param segmentIndex the index of the segment
   * @param value        the built segment instance to add
   */
  private void addListBuilderValue(int segmentIndex, Object value) {
    if (!getCollectionBuilderValueMap().containsKey(segmentIndex)) {
      getCollectionBuilderValueMap().put(segmentIndex, new LinkedList<>());
    }
    getCollectionBuilderValueMap().get(segmentIndex).addLast(value);
  }

  /**
   * Returns the parent group builder.
   *
   * @return the parent group builder, or null if this is the root
   */
  @Override
  public GroupBuilder<? extends GroupBuilder<?, ?>, ?> getParent() {
    return parent;
  }

  /**
   * Resets this group builder to initial state. Clears builder queue, resets all segment
   * builders, and clears collected values.
   */
  @Override
  public void reset() {
    currentHandledIndex = -1;
    getBuilderQueue().clear();
    getBuilderQueue().addLast(this);
    resetBuilders();
    getCollectionBuilderValueMap().clear();
  }

  /**
   * Resets all segment builders.
   */
  private void resetBuilders() {
    for (var builder : getSegmentBuilders()) {
      builder.reset();
    }
  }
}
