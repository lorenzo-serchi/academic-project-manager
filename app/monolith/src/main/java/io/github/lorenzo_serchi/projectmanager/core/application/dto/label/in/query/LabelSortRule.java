/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record LabelSortRule(@Nonnull LabelSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum LabelSortField implements SortField {
    DEPTH,
    NAME,
    CREATED_AT,
  }
}
