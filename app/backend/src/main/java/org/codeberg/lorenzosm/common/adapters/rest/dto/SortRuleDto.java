/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.dto;


import jakarta.annotation.Nonnull;

public interface SortRuleDto {
  @Nonnull
  SortFieldDto sortField();

  @Nonnull
  SortDirectionDto sortDirection();
}