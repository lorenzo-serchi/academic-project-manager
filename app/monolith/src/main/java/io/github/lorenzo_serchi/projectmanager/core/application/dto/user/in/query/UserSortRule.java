/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record UserSortRule(@Nonnull UserSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum UserSortField implements SortField {
    LAST_NAME,
    CREATED_AT
  }
}
