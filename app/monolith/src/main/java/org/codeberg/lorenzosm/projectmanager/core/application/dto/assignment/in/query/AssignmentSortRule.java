/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record AssignmentSortRule(
    @Nonnull AssignmentSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum AssignmentSortField implements SortField {
    PROGRESS,
    ASSIGNED_AT,
    LAST_ACTIVE_AT,
    SCORE,
  }
}
