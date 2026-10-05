/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;

@FunctionalInterface
public interface FieldGenerator<T> {

  @Nonnull
  T generate(@Nonnull GenerationContext ctx);
}
