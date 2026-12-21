/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.statistics;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Set;

public interface StatisticType<T> {

  @Nonnull
  Set<T> getContributions();

  @Nullable
  Integer getLimit();

  int getLimitNonNull();
}
