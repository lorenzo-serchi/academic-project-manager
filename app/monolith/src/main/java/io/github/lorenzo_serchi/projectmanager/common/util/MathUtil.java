/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util;

public final class MathUtil {

  private MathUtil() {
    // This utility class should not be instantiated
  }

  public static byte toByteExact(int x) {
    return toByteExact((long) x);
  }

  public static byte toByteExact(long x) {
    if (x < Byte.MIN_VALUE || x > Byte.MAX_VALUE) {
      throw new ArithmeticException("Overflow: " + x);
    }
    return (byte) x;
  }

  public static short toShortExact(int x) {
    return toShortExact((long) x);
  }

  public static short toShortExact(long x) {
    if (x < Short.MIN_VALUE || x > Short.MAX_VALUE) {
      throw new ArithmeticException("Overflow: " + x);
    }
    return (short) x;
  }
}
