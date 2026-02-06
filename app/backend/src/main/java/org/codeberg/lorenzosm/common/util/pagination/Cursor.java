/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.util.pagination;

public record Cursor(long key) {

  public static final Cursor DEFAULT_CURSOR = new Cursor(1L);

  public Cursor {
    if (key < 1) {
      throw new IllegalArgumentException("Key must be greater than or equal to 1.");
    }
  }
}
