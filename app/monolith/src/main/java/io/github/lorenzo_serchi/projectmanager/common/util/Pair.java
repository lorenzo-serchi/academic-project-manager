/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util;

import jakarta.annotation.Nonnull;
import java.util.Objects;

public record Pair<L, R>(@Nonnull L left, @Nonnull R right) {
  public Pair {
    Objects.requireNonNull(left);
    Objects.requireNonNull(right);
  }

  public static <L, R> @Nonnull Pair<L, R> of(@Nonnull L left, @Nonnull R right) {
    return new Pair<>(left, right);
  }
}
