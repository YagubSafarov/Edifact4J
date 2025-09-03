package com.enjingames.edifact.utils;

/**
 * Utility class for char and CharSequence operations.
 */
public class CharUtils {

  /**
   * Private constructor to prevent instantiation of utility class.
   */
  private CharUtils() {
    // no-op
  }

  /**
   * Compares two CharSequence instances for equality.
   *
   * @param a first CharSequence
   * @param b second CharSequence
   * @return true if both sequences are equal or both null, false otherwise
   */
  public static boolean charSequenceEquals(CharSequence a, CharSequence b) {
    if (a == b) {
      return true;
    }
    if (a == null || b == null) {
      return false;
    }
    if (a.length() != b.length()) {
      return false;
    }

    for (int i = 0; i < a.length(); i++) {
      if (a.charAt(i) != b.charAt(i)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Checks if a char is contained in any of the given char arrays.
   *
   * @param c      char to check
   * @param arrays varargs of char arrays
   * @return true if c is found in any array, false otherwise
   */
  public static boolean containsChar(char c, char[]... arrays) {
    for (char[] arr : arrays) {
      for (char ch : arr) {
        if (ch == c) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Checks if a char is an uppercase ASCII letter.
   *
   * @param c char to check
   * @return true if uppercase A-Z, false otherwise
   */
  public static boolean isUpper(char c) {
    return c >= 'A' && c <= 'Z';
  }

  /**
   * Checks if the chars in buffer starting at position 'start' equal the given chars.
   *
   * @param buffer source char array
   * @param start  start index in buffer
   * @param chars  chars to compare against
   * @return true if buffer contains chars at start matching given chars, false otherwise
   */
  public static boolean equals(char[] buffer, int start, char... chars) {
    int total = start + chars.length;
    if (total > buffer.length) {
      return false;
    }

    for (int i = 0; i < chars.length; i++) {
      if (buffer[start + i] != chars[i]) {
        return false;
      }
    }
    return true;
  }

  /**
   * Encodes the first three characters of a {@link CharSequence} into a single {@code int}.
   * Each character is stored in one byte of the resulting integer in big-endian order:
   * <ul>
   *   <li>Most significant byte (bits 16–23) contains the first character</li>
   *   <li>Middle byte (bits 8–15) contains the second character</li>
   *   <li>Least significant byte (bits 0–7) contains the third character</li>
   * </ul>
   * Only the lowest 8 bits of each character are stored.
   * Characters with code points > 255 will be truncated.
   *
   * @param str3 the {@link CharSequence} containing at least 3 characters to encode
   * @return an {@code int} representing the three characters packed into bytes
   * @throws IllegalArgumentException if {@code str3} has fewer than 3 characters
   */
  public static int encode3(CharSequence str3) {
    if (str3.length() < 3) {
      throw new IllegalArgumentException("Input must have at least 3 characters");
    }
    return encode3(str3.charAt(0), str3.charAt(1), str3.charAt(2));
  }

  /**
   * Encodes three chars into a single int.
   *
   * @param c1 first char (most significant byte)
   * @param c2 second char
   * @param c3 third char (least significant byte)
   * @return encoded int
   */
  public static int encode3(char c1, char c2, char c3) {
    return (c1 << 16) | (c2 << 8) | c3;
  }

  /**
   * Decodes an {@code int} previously encoded with {@link #encode3(CharSequence)} back into a
   * {@link String} of three characters.
   *
   * <ul>
   *   <li>Bits 16–23 → first character</li>
   *   <li>Bits 8–15 → second character</li>
   *   <li>Bits 0–7 → third character</li>
   * </ul>
   *
   * @param value the integer encoding three characters
   * @return a {@link String} containing the three decoded characters
   */
  public static String decode3(int value) {
    char c1 = (char) ((value >> 16) & 0xFF);
    char c2 = (char) ((value >> 8) & 0xFF);
    char c3 = (char) (value & 0xFF);
    return new String(new char[]{c1, c2, c3});
  }
}
