package com.enjingames.edifact.core;

import edu.umd.cs.findbugs.annotations.NonNull;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * A lightweight, read-only CharSequence implementation backed by a char array. This class provides
 * a view into a subsequence of a char array without copying. It supports standard CharSequence
 * operations like length, charAt, and subSequence.
 * <p>
 * Equality and hashCode are based on the sequence content, not the underlying array reference.
 * </p>
 */
public class CharArrayCharSequence implements CharSequence {

  private final char[] data;
  private final int offset;
  private final int length;

  /**
   * Creates a new CharArrayCharSequence backed by the given char array, starting at the specified
   * offset and with the specified length.
   *
   * @param data   the backing char array
   * @param offset the start index in the char array (inclusive)
   * @param length the length of the subsequence
   * @throws IndexOutOfBoundsException if offset or length are invalid for the array
   */
  @SuppressFBWarnings(value = "EI_EXPOSE_REP2",
      justification = "Performance is critical, and the calling code does not modify the array")
  public CharArrayCharSequence(char[] data, int offset, int length) {
    this.data = data;
    this.offset = offset;
    this.length = length;
  }

  @Override
  public int length() {
    return length;
  }

  @Override
  public char charAt(int index) {
    if (index < 0 || index >= length) {
      throw new IndexOutOfBoundsException();
    }
    return data[offset + index];
  }

  @NonNull
  @Override
  public CharSequence subSequence(int start, int end) {
    if (start < 0 || end > length || start > end) {
      throw new IndexOutOfBoundsException();
    }
    return new CharArrayCharSequence(data, offset + start, end - start);
  }

  @NonNull
  @Override
  public String toString() {
    return new String(data, offset, length);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null) {
      return false;
    }

    if (obj instanceof CharSequence other) {
      if (this.length != other.length()) {
        return false;
      }

      for (int i = 0; i < length; i++) {
        if (this.data[this.offset + i] != other.charAt(i)) {
          return false;
        }
      }
      return true;
    }

    return false;
  }

  @Override
  public int hashCode() {
    int h = 0;
    for (int i = 0; i < length; i++) {
      h = 31 * h + data[offset + i];
    }
    return h;
  }
}
