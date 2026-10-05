/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

@FunctionalInterface
public interface NullableFieldGenerator<T> {

  @Nullable
  T generate(@Nonnull GenerationContext ctx);
}
