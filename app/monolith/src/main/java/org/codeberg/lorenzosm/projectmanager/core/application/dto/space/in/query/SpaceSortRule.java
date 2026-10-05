/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record SpaceSortRule(@Nonnull SpaceSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum SpaceSortField implements SortField {
    NAME,
    CREATED_AT,
    MEMBERS_COUNT,
  }
}
