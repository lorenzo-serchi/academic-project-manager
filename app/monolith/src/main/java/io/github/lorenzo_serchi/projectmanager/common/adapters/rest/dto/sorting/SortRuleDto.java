/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting;

import jakarta.annotation.Nonnull;

public interface SortRuleDto<F extends SortFieldDto> {
  @Nonnull
  F sortField();

  @Nonnull
  SortDirectionDto sortDirection();
}
