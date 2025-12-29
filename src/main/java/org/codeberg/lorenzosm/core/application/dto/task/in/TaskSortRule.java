/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.task.Task;

public record TaskSortRule(
    @Nonnull TaskSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Task> {

  public enum TaskSortField implements SortField {
    PROGRESS,
    MODIFIED_AT,
    ASSIGNED_AT,
    TITLE
  }
}
