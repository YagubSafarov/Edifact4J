package ${packageName};

import com.enjingames.edifact.core.*;
import com.enjingames.edifact.annotations.EdifactElement;
import com.enjingames.edifact.converters.FieldConverter;
import ${modelType};

import java.text.ParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Builder implementation for the EDIFACT segment or group ${className}.
 *
 * <p>This builder parses segment elements from the {@link SegmentView} and
 * converts them into an instance of the model class {@code ${modelClass}}.
 * It supports both simple elements and nested component elements.</p>
 *
 * @param <${className}> the type of this builder
 * @param <${modelClass}> the type of the model built by this builder
 */
public class ${className} implements Builder<${className}, ${modelClass}> {

  /** The built model instance. */
  private ${modelClass} model;

  /** Array of segment element metadata describing this segment's elements. */
  private SegmentElementInfo[] elements;

  /** Index of the last handled element in the current segment. */
  private int currentHandledIndex;

  /**
   * Constructs a new builder instance.
   *
   * @param parent the parent group builder (may be null for root segments)
   * @param elements metadata describing the segment elements
   */
  public ${className}(GroupBuilder<?, ?> parent, SegmentElementInfo[] elements) {
    this.elements = elements;
  }

  /**
   * Returns the index of the last element handled by this builder.
   *
   * @return current handled index in the segment elements
   */
  @Override
  public int getCurrentHandledIndex() {
    return currentHandledIndex;
  }

  /**
   * Processes the given {@link SegmentView} and populates the model instance.
   *
   * @param segmentView the segment view containing element values
   * @param context the EDIFACT processing context
   * @param service the EDIFACT service used for converter lookup
   * @return true if processing was successful, false otherwise
   */
  @Override
  public boolean handle(SegmentView segmentView, EdifactContext context, EdifactService service) 
      throws ParseException {
    model = new ${modelClass}();

<#list elements as element>
    if (segmentView.getElementCount() > ${element.position}) {
      <#if element.isComponent>
      ${element.componentType} component = new ${element.componentType}();
      boolean componentNotNull = false;

      <#list element.componentElements as compElement>
      if (segmentView.getComponentElementCount(${element.position}) > ${compElement.position}) {
        ElementInfo compElementAnnotation = elements[${element.position}].getChildren()[${compElement.position}];
        if (compElementAnnotation != null) {
          CharSequence data = segmentView.getComponent(${element.position}, ${compElement.position});
          if (data.length() > 0) {
            componentNotNull = true;
            FieldConverter<${compElement.type}> converter = service.findFieldConverter(${compElement.type}.class);
            if (converter != null) {
              component.set${compElement.name?cap_first}(
                  converter.deserialize(compElementAnnotation, data, context));
            }
          }
        }
      }
      </#list>

      if (componentNotNull) {
        model.set${element.name?cap_first}(component);
      }
      <#else>
      FieldConverter<${element.type}> converter = service.findFieldConverter(${element.type}.class);
      if (converter != null) {
        model.set${element.name?cap_first}(
            converter.deserialize(
                elements[${element.position}],
                segmentView.getElement(${element.position}),
                context));
      }
      </#if>
    }
</#list>

    currentHandledIndex = segmentView.getElementCount() - 1;
    return true;
  }

  /**
   * Resets the builder to its initial state, clearing any previously built model.
   */
  @Override
  public void reset() {
    currentHandledIndex = -1;
    model = null;
  }

  /**
   * Finalizes the building process by resetting the current handled index.
   * This prepares the builder for reuse or ensures the model is ready for retrieval.
   */
  @Override
  public void complete() {
    currentHandledIndex = -1;
  }

  /**
   * Returns the model instance built by this builder.
   *
   * @return the built model object
   */
  @Override
  public ${modelClass} getBuildResult() {
    return model;
  }

  /**
   * Creates a new builder instance, optionally linked to the given parent builder.
   * For segment builders, this method may return null.
   *
   * @param parent the parent builder
   * @return a new builder instance or null if not applicable
   */
  @Override
  public ${className} newBuilderInstance(Builder<? extends Builder<?, ?>, ?> parent) {
<#if isSegment?? && isSegment>
    return null;
<#else>
    return new ${className}((GroupBuilder<? extends GroupBuilder<?, ?>, ?>) parent, elements);
</#if>
  }
}
