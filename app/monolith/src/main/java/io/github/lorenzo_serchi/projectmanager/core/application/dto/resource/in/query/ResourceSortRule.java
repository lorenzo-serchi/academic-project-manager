/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record ResourceSortRule(
    @Nonnull ResourceSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum ResourceSortField implements SortField {
    DEPTH,
    NAME,
    SIZE,
    CREATED_AT,
  }
}
