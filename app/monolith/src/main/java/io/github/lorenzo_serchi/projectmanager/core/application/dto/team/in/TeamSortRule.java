/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record TeamSortRule(@Nonnull TeamSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum TeamSortField implements SortField {
    LAST_ACTIVE,
    CREATED_AT,
    MEMBERS_COUNT
  }
}
