package ${packageName};

import ${modelFullClassName};
import java.io.IOException;
<#list imports as import>
import ${import};
</#list>

/**
 * Serializer implementation for the EDIFACT message model {@link ${modelClassName}}.
 *
 * <p>Serializes the model instance into EDIFACT format according to the
 * message schema and EDIFACT parameters provided by the context.</p>
 */
public class ${className} implements SerializerBase<${modelClassName}> {

  /** Schema instance containing segment and element metadata for serialization. */
  Schema schema = new ${modelClassName}Schema();

<#list segments as segment>
  <#if segment.isGroup && (segment.isCollection || segment.isArray) && segment.modelClassName??>
  /** Serializer for nested group segment collection or array */
  ${segment.modelClassPackage}.generated.${segment.modelClassName}Serializer ${segment.fieldName}Serializer =
      new ${segment.modelClassPackage}.generated.${segment.modelClassName}Serializer();
  </#if>
</#list>

  /**
   * Serializes the given EDIFACT model instance into the provided {@link Appendable}.
   *
   * @param context EDIFACT parsing context containing serialization parameters
   * @param edifactService Service to find field converters for element serialization
   * @param builder Target Appendable to write the serialized EDIFACT message
   * @param data Model instance to serialize
   */
  @Override
  public void handle(
      EdifactContext context,
      EdifactService edifactService,
      Appendable builder,
      ${modelClassName} data)
      throws IOException {
<#if hasPreamble>
    // Serialize preamble if present
    if (data.getPreamble() != null) {
      builder.append(data.getPreamble());
      builder.append("\r\n");
    }
</#if>
<#if isRoot>
    // Serialize UNA segment if parameters are customized (not default)
    if (!context.getEdifactParameters().isDefault()) {
      builder.append("UNA");
      builder.append(context.getEdifactParameters().getComponentDataElementSeparator());
      builder.append(context.getEdifactParameters().getDataElementSeparator());
      builder.append(context.getEdifactParameters().getDecimalNotation());
      builder.append(context.getEdifactParameters().getReleaseIndicator());
      builder.append(context.getEdifactParameters().getReservedSymbol());
      builder.append(context.getEdifactParameters().getSegmentTerminator());
    }
</#if>

    // Iterate through all segments defined in the schema
<#list segments as segment>
    <#if !segment.isGroup>
    if (data.get${segment.capitalizedFieldName}() != null) {
      if (schema.getSegmentInfoList().get(0).isRequireCaching()) {
        context.addSerializationCache(schema.getSegmentInfoList().get(${segment.index}).getName(), data.get${segment.capitalizedFieldName}());
      }
      // Append segment name and data element separator
      builder.append(schema.getSegmentInfoList().get(${segment.index}).getName());
      builder.append(context.getEdifactParameters().getDataElementSeparator());

      // Serialize each element in the segment
      <#list segment.elements as element>
        <#if element.isComponent>
        if (data.get${element.segmentCapitalizedFieldName}().get${element.capitalizedFieldName}() != null) {
          <#list element.children as child>
          edifactService.findFieldConverter(${child.type}.class)
              .serialize(
                  builder,
                  schema.getSegmentInfoList().get(${segment.index}).getElements()[${element.position}]
                      .getChildren()[${child.position}],
                  context,
                  data.get${element.segmentCapitalizedFieldName}().get${element.capitalizedFieldName}()
                      .get${child.capitalizedFieldName}());
          <#if child_has_next>
          builder.append(context.getEdifactParameters().getComponentDataElementSeparator());
          </#if>
          </#list>
        }
        <#else>
        edifactService.findFieldConverter(${element.type}.class)
            .serialize(
                builder,
                schema.getSegmentInfoList().get(${segment.index}).getElements()[${element.position}],
                context,
                data.get${element.segmentCapitalizedFieldName}().get${element.capitalizedFieldName}());
        </#if>
        builder.append(context.getEdifactParameters().getDataElementSeparator());
      </#list>

      // Append segment terminator
      builder.append(context.getEdifactParameters().getSegmentTerminator());
    }
    <#else>
      <#if segment.isArray && segment.modelClassName??>
    if (data.get${segment.capitalizedFieldName}() != null) {
      for (${segment.elementType} value : data.get${segment.capitalizedFieldName}()) {
        ${segment.fieldName}Serializer.handle(context, edifactService, builder, value);
      }
    }
      <#elseif segment.isCollection && segment.modelClassName??>
    if (data.get${segment.capitalizedFieldName}() != null) {
      for (var value : data.get${segment.capitalizedFieldName}()) {
        ${segment.fieldName}Serializer.handle(context, edifactService, builder, value);
      }
    }
      </#if>
    </#if>
</#list>
  }
}
