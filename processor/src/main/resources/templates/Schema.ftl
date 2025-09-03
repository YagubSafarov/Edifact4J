package ${packageName};

import com.enjingames.edifact.core.*;
import com.enjingames.edifact.utils.CharUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EDIFACT message or group schema class that holds segment indexes,
 * segment list, and segment element metadata.
 *
 * <p>This class builds the necessary data structures used for
 * processing and parsing EDIFACT messages.</p>
 */
public class ${className} extends SchemaBase {

  /**
   * Initializes the index map where the key is the encoded
   * three-character segment name and the value is a list of
   * segment position indexes within the message.
   */
  @Override
  protected Map<Integer, List<Integer>> buildIndexes() {
    Map<Integer, List<Integer>> result = new HashMap<>();
<#list indexMap?keys as key>
    result.put(
        CharUtils.encode3("${key}"),
        List.of(${indexMap[key]?join(", ")})
    );
</#list>
    return result;
  }

  /**
   * Builds the list of segment metadata {@link SegmentInfo}, including
   * name, index, grouping flags, caching flags, collection flags,
   * and the description of segment elements {@link SegmentElementInfo}.
   */
  @Override
  protected List<SegmentInfo> buildSegmentElements() {
    return List.of(
<#list segmentElements as segment>
      new SegmentInfo(
          "${segment.name}",
          ${segment.index},
          ${segment.isGroup?c},
          ${segment.isRequireCaching?c},
          ${segment.isCollection?c},
          ${segment.isArray?c},
          new SegmentElementInfo[] {
<#list segment.elements as element>
            new SegmentElementInfo(
                "${element.name}",
                "${element.format}",
                ${element.position},
                ${element.isComponent?c},
                <#if element.isComponent>
                new ElementInfo[] {
<#list element.children as child>
                  new ElementInfo("${child.name}", "${child.format}", ${child.position})<#if child_has_next>,</#if>
</#list>
                }
                <#else>
                new ElementInfo[0]
                </#if>
            )<#if element_has_next>,</#if>
</#list>
          }
      )<#if segment_has_next>,</#if>
</#list>
    );
  }
}
