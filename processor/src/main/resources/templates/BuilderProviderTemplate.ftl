package ${packageName};

import com.enjingames.edifact.core.EdifactBuilderProvider;
import com.enjingames.edifact.core.SegmentHandler;
import com.enjingames.edifact.core.SerializerBase;

import java.util.HashMap;
import java.util.Map;

/**
 * Registry implementation that provides mappings between model classes
 * and their corresponding builders and serializers.
 *
 * <p>This class implements {@link EdifactBuilderProvider} and supplies
 * segment handlers (builders) and serializers for each model type.
 * The mappings are generated dynamically from the provided model mappings.</p>
 */
public class EdifactBuilderRegistry implements EdifactBuilderProvider {

  /**
   * Returns a map associating each model class with its {@link SegmentHandler} builder.
   *
   * @return a map where keys are model classes and values are segment handler instances
   */
  @Override
  public Map<Class<?>, SegmentHandler> getBuilderMappings() {
    Map<Class<?>, SegmentHandler> handlers = new HashMap<>();
<#list modelMappings as mapping>
    handlers.put(${mapping.modelType}.class, new ${mapping.builderType}Builder());
</#list>
    return handlers;
  }

  /**
   * Returns a map associating each model class with its serializer.
   *
   * @return a map where keys are model classes and values are serializer instances
   */
  @Override
  public Map<Class<?>, SerializerBase<?>> getSerializers() {
    Map<Class<?>, SerializerBase<?>> serializers = new HashMap<>();
<#list modelMappings as mapping>
    serializers.put(${mapping.modelType}.class, new ${mapping.builderType}Serializer());
</#list>
    return serializers;
  }
}