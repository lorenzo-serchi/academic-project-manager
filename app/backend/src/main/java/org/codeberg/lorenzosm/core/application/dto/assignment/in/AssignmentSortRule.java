/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;

public record AssignmentSortRule(
    @Nonnull AssignmentSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Assignment> {

  public enum AssignmentSortField implements SortField {
    PROGRESS,
    ASSIGNED_AT,
    SCORE,
    TASK_TITLE
  }
}
