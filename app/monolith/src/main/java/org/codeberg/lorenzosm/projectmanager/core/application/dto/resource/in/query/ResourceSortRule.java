/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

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
