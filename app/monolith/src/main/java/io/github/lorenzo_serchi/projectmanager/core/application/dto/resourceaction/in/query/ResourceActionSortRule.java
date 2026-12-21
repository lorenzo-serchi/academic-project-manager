/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record ResourceActionSortRule(
    @Nonnull ResourceActionSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum ResourceActionSortField implements SortField {
    TIMESTAMP
  }
}
