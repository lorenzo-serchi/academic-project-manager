/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record SpaceSortRule(@Nonnull SpaceSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum SpaceSortField implements SortField {
    NAME,
    CREATED_AT,
    MEMBERS_COUNT,
  }
}
