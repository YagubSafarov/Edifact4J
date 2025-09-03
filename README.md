# Edifact4J

**Edifact4J** is a small Java library for serializing and deserializing EDIFACT messages using
annotations.

No runtime reflection. Code generation is used during compilation.

---

## Features

- Annotation-based EDIFACT mapping
- Serialization and deserialization of EDIFACT messages
- Support for nested groups and arrays
- Compile-time code generation
- No runtime reflection

---

## Caching Segments

The `@EdifactSegment` annotation supports an optional `cache` parameter. When set to `true`, the segment is stored in the `EdifactContext` during serialization or deserialization. This allows you to retrieve the segment's data later using `context.getFromSerializationCache` or `context.getFromDeserializationCache`. This feature is particularly useful when you need to apply different date or time formatters based on data within the document, as demonstrated in the `CustomEdifactService` example below.

Example usage in a model class:

```java
@EdifactSegment(name = "UNB", cache = true)
private UNBSegment unb;
```

During processing, you can retrieve the cached segment from the context to make decisions, such as selecting appropriate formatters.

---

## Example

### Dependencies

```xml

<dependencies>
<!--  Runtime-->
  <dependency>
    <groupId>com.enjingames.edifact</groupId>
    <artifactId>runtime</artifactId>
    <version>1.0.0</version>
  </dependency>
<!--  Processor-->
  <dependency>
    <groupId>com.enjingames.edifact</groupId>
    <artifactId>processor</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
  </dependency>
</dependencies>
 ```

### Deserialize and Serialize

```java
 public static void main(String[] args) {

  try {
    EdifactService edifactService = new CustomEdifactService();

    EdifactMapper edifactMapper = EdifactMapper.create(edifactService);

    String ediString =
        """
            THIS IS A TEST MESSAGE PREAMBLE\n
            UNB+IATA:1+senderIdentification:partnerIdentificationCodeQualifier:addressForReverseRouting+'
            SRC++'
            RCI+companyIdentification 1:reservationControlNumber 1:reservationControlType 1:030925:1231+12:31+'
            SRC++'
            RCI+companyIdentification 2:reservationControlNumber 2:reservationControlType 2:040925:1331+13:31+'
            SRC++'
            RCI+companyIdentification 3:reservationControlNumber 3:reservationControlType 3:050925:1431+14:31+'
            """;
    
    var iataModel = edifactMapper.deserialize(ediString, IATA.class);

    var serializedString = edifactMapper.serializeToString(iataModel);

  } catch (IOException | ParseException e) {
    e.printStackTrace();
  }
}
 ```

### Custom Edifact Service

```java
public class CustomEdifactService implements EdifactService {

  private final Map<Integer, Map<String, String>> formatterMap = new HashMap<>();

  public CustomEdifactService() {
    formatterMap.put(0, Collections.singletonMap("RCISegment.time", "HH:mm"));
    formatterMap.put(1, Collections.singletonMap("RCISegment.time", "HH:mm"));
  }

  @Override
  public String getFormatter(ElementInfo element, EdifactContext context) {
    Integer version = switch (context.getProcessingMode()) {
      case ProcessingMode.DESERIALIZATION -> {
        SegmentBlob unbSegmentBlob = context.getFromDeserializationCache("UNB");
        yield Integer.parseInt(unbSegmentBlob.getValues()[0].getComponentValues()[1]);
      }
      case ProcessingMode.SERIALIZATION -> {
        UNBSegment unbSegmentCached = (UNBSegment) context.getFromSerializationCache("UNB");
        yield unbSegmentCached.getSyntaxIdentifier().getVersion();
      }
    };

    if (formatterMap.containsKey(version)
        && formatterMap.get(version).containsKey(element.getName())) {

      return formatterMap.get(version).get(element.getName());
    }

    return element.getFormat();
  }
}
 ```

### Models

```java

import com.enjingames.edifact.annotations.EdifactMessage;
import com.enjingames.edifact.annotations.EdifactPreamble;
import com.enjingames.edifact.annotations.EdifactSegment;
import com.enjingames.edifact.annotations.EdifactSegmentGroup;
import java.util.List;

@EdifactMessage
public class IataMessage {

  @EdifactPreamble
  private String preamble;
  @EdifactSegment(name = "UNB")
  private UNBSegment unb;
  @EdifactSegmentGroup
  private List<Group1> group1;

  // Getters and setters...
}
 ```

```java
import com.enjingames.edifact.annotations.EdifactElement;

public class UNBSegment {

  @EdifactElement(position = 0)
  private SyntaxIdentifierComponent syntaxIdentifier;
  @EdifactElement(position = 1)
  private InterchangeSenderComponent interchangeSender;

  // Getters and setters...
}
 ```

```java
import com.enjingames.edifact.annotations.EdifactElement;

public class SyntaxIdentifierComponent {

  @EdifactElement(position = 0)
  private String identifier;
  @EdifactElement(position = 1)
  private Integer version;

  // Getters and setters...
}
 ```

```java
import com.enjingames.edifact.annotations.EdifactElement;

public class InterchangeSenderComponent {

  @EdifactElement(position = 0)
  private String senderIdentification;
  @EdifactElement(position = 1)
  private String partnerIdentificationCodeQualifier;
  @EdifactElement(position = 2)
  private String addressForReverseRouting;

  // Getters and setters...
}
 ```

```java
import com.enjingames.edifact.annotations.EdifactSegment;

public class Group1 {

  @EdifactSegment(name = "SRC")
  private SRCSegment src;
  @EdifactSegment(name = "RCI")
  private RCISegment rci;

  // Getters and setters...
}
 ```

```java
import com.enjingames.edifact.annotations.EdifactElement;

public class SRCSegment {

  @EdifactElement(position = 0)
  private SegmentRepetitionControlDetailsComponent segmentRepetitionControlDetails;

  // Getters and setters...
}
 ```

```java
import com.enjingames.edifact.annotations.EdifactElement;

public class SegmentRepetitionControlDetailsComponent {

  @EdifactElement(position = 0)
  private Integer quantity;
  @EdifactElement(position = 1)
  private Integer numberOfUnits;
  @EdifactElement(position = 2)
  private Integer totalNumberOfItems;

  // Getters and setters...
}
 ```

```java
public class RCISegment {

  @EdifactElement(position = 0)
  private ReservationControlInformationComponent reservationControlInformation;
  @EdifactElement(position = 1, format = "HH:mm")
  private LocalTime time;

  // Getters and setters...
}
 ```

```java
import com.enjingames.edifact.annotations.EdifactElement;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationControlInformationComponent {

  @EdifactElement(position = 0)
  private String companyIdentification;
  @EdifactElement(position = 1)
  private String reservationControlNumber;
  @EdifactElement(position = 2)
  private String reservationControlType;
  @EdifactElement(position = 3, format = "ddMMyy")
  private LocalDate firstDate;
  @EdifactElement(position = 4, format = "HHmm")
  private LocalTime time;

  // Getters and setters...
}
 ```
