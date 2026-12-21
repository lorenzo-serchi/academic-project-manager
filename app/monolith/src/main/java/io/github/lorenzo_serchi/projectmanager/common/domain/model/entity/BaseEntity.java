/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public interface BaseEntity<I> {

  @Nullable
  I getId();

  @Nonnull
  I getIdNonNull();
}
