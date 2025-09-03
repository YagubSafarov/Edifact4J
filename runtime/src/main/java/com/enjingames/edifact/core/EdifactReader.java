package com.enjingames.edifact.core;

import com.enjingames.edifact.utils.CharUtils;
import java.io.IOException;
import java.io.Reader;
import java.text.ParseException;

/**
 * Reads EDIFACT messages from a character stream. It detects UNA segment or infers default
 * separators, parses segments, and notifies a {@link SegmentHandler} for each parsed segment.
 */
public class EdifactReader {

  private char elementSep;
  private char componentSep;
  private char release;
  private char segmentTerminator;
  private final char[] buffer;
  private final EdifactService service;
  private final SegmentView view;

  /**
   * Constructs an EdifactReader with a given buffer size.
   *
   * @param bufferSize size of the internal read buffer
   * @param service    the associated EDIFACT service used during parsing
   */
  public EdifactReader(int bufferSize, EdifactService service) {
    this.buffer = new char[bufferSize];
    this.view = new SegmentView(this.buffer.length);
    this.service = service;
  }

  /**
   * Initializes EDIFACT context with separators from the EdifactParameters.
   *
   * @param context the EDIFACT parsing context
   */
  private void initializeContext(EdifactContext context) {
    this.elementSep = context.getEdifactParameters().getDataElementSeparator();
    this.componentSep = context.getEdifactParameters().getComponentDataElementSeparator();
    this.release = context.getEdifactParameters().getReleaseIndicator();
    this.segmentTerminator = context.getEdifactParameters().getSegmentTerminator();
  }

  /**
   * Parses an EDIFACT message from the given reader and processes segments using the provided
   * handler.
   *
   * @param reader  the input source
   * @param handler the segment handler that receives parsed segments
   * @return the initialized EDIFACT context
   * @throws IOException      on I/O error during reading
   * @throws ParseException   on EDIFACT parsing error (e.g., invalid UNA segment)
   */
  public synchronized EdifactContext parse(Reader reader, SegmentHandler handler)
      throws IOException, ParseException {
    int length;
    int start = 0;
    int pos = 0;
    boolean edifactStarted = false;
    EdifactContext context = null;


    handler.preDeserialize();

    while (true) {
      int readCount = reader.read(buffer, pos, buffer.length - pos);

      if (readCount <= 0) {
        break;
      }

      length = readCount + pos;
      pos = 0;

      if (!edifactStarted) {
        for (int i = 0; i < length - 3; i++) {
          if (CharUtils.equals(buffer, i, 'U', 'N', 'A')) {
            start = i + 9;

            while (start < length && (buffer[start] == '\r' || buffer[start] == '\n')) {
              start++;
            }

            int preambleLength = i;
            while (preambleLength > 0 && (buffer[preambleLength - 1] == '\r'
                || buffer[preambleLength - 1] == '\n')) {
              preambleLength--;
            }

            if (preambleLength > 0) {
              handler.setPreamble(
                  new CharArrayCharSequence(buffer, 0, preambleLength));
            }

            EdifactParameters edifactParameters = new EdifactParameters(
                buffer[i + 3], buffer[i + 4], buffer[i + 5],
                buffer[i + 6], buffer[i + 7], buffer[i + 8]
            );

            context = new EdifactContext(ProcessingMode.DESERIALIZATION);
            context.setEdifactParameters(edifactParameters);

            edifactStarted = true;
            initializeContext(context);
            break;
          } else if (CharUtils.isUpper(buffer[i]) && CharUtils.isUpper(buffer[i + 1])
              && CharUtils.isUpper(buffer[i + 2]) && (buffer[i + 3] == '+'
              || buffer[i + 3] == ':')) {
            start = i;

            int preambleLength = start;
            while (preambleLength > 0 && (buffer[preambleLength - 1] == '\r'
                || buffer[preambleLength - 1] == '\n')) {
              preambleLength--;
            }

            if (preambleLength > 0) {
              handler.setPreamble(
                  new CharArrayCharSequence(buffer, 0, preambleLength));
            }

            context = new EdifactContext(ProcessingMode.DESERIALIZATION);
            context.setEdifactParameters(new EdifactParameters());
            edifactStarted = true;
            initializeContext(context);
            break;
          }
        }

        if (!edifactStarted) {
          if (length == buffer.length) {
            int shift = buffer.length / 2;
            System.arraycopy(buffer, shift, buffer, 0, buffer.length - shift);
            pos = buffer.length - shift;
          } else {
            pos = length;
          }
          continue;
        }

        // Shift buffer
        int newLength = length - start;
        System.arraycopy(buffer, start, buffer, 0, newLength);
        length = newLength;
        start = 0;
      }

      // Parse segments
      while (pos < length) {
        if (buffer[pos] == segmentTerminator) {
          int segmentEnd = pos;
          extractSegment(buffer, start, segmentEnd, view);
          handler.onSegment(view, context, service);

          int nextPos = pos + 1;
          while (nextPos < length && (buffer[nextPos] == '\r'
              || buffer[nextPos] == '\n')) {
            nextPos++;
          }

          start = nextPos;
          pos = nextPos - 1;
        }
        pos++;
      }

      if (start < length) {
        int remaining = length - start;
        System.arraycopy(buffer, start, buffer, 0, remaining);
        start = 0;
        pos = remaining;
      } else {
        start = 0;
        pos = 0;
      }
    }

    // Process remaining buffer (edge case: no segment terminator at end)
    if (start < pos) {
      extractSegment(buffer, start, pos, view);
      handler.onSegment(view, context, service);
    }
    handler.postDeserialize();
    return context;
  }

  /**
   * Extracts a segment from the buffer and fills the given SegmentView with parsed elements and
   * components.
   *
   * @param sourceBuffer source buffer
   * @param start        start index (inclusive)
   * @param end          end index (exclusive)
   * @param view         view object to populate
   */
  private void extractSegment(char[] sourceBuffer, int start, int end, SegmentView view) {
    int length = end - start;
    System.arraycopy(sourceBuffer, start, view.buffer, 0, length);

    view.tagStart = 0;
    int sep = -1;
    for (int i = 0; i < length; i++) {
      if (view.buffer[i] == elementSep) {
        sep = i;
        break;
      }
    }
    view.tagLength = (sep == -1) ? length : sep;

    if (sep == -1) {
      view.elementCount = 0;
      return;
    }

    int pos = sep + 1;
    boolean inRelease = false;
    view.elementCount = 0;

    for (int i = pos; i <= length; i++) {
      if (i == length || (view.buffer[i] == elementSep && !inRelease)) {
        int elStart = pos;
        int elLength = i - pos;

        view.elementStart[view.elementCount] = elStart;
        view.elementLength[view.elementCount] = elLength;
        parseComponents(view.buffer, elStart, i, view, view.elementCount);
        view.elementCount++;
        pos = i + 1;
      } else if (view.buffer[i] == release) {
        inRelease = !inRelease;
      } else {
        inRelease = false;
      }
    }
  }

  /**
   * Parses components within an element and updates the given SegmentView.
   *
   * @param buffer       input buffer
   * @param start        component parsing start index
   * @param end          component parsing end index
   * @param view         segment view to update
   * @param elementIndex index of the element being parsed
   */
  private void parseComponents(char[] buffer, int start, int end, SegmentView view,
                               int elementIndex) {
    int pos = start;
    int compCount = 0;
    boolean inRelease = false;

    for (int i = start; i <= end; i++) {
      if (i == end || (buffer[i] == componentSep && !inRelease)) {
        int compStart = pos;
        int compLength = i - pos;

        view.componentStart[elementIndex][compCount] = compStart;
        view.componentLength[elementIndex][compCount] = compLength;
        compCount++;

        pos = i + 1;
      } else if (buffer[i] == release) {
        inRelease = !inRelease;
      } else {
        inRelease = false;
      }
    }

    view.componentCount[elementIndex] = compCount;
  }
}
