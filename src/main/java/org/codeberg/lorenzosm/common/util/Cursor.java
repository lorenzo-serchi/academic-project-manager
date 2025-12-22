/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.util;

public record Cursor(long key) {

  public Cursor {
    if (key < 0) {
      throw new IllegalArgumentException("Key must be greater than or equal to zero.");
    }
  }
}
