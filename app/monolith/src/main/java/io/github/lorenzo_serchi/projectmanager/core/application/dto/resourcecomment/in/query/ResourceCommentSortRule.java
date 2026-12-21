/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record ResourceCommentSortRule(
    @Nonnull ResourceCommentSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum ResourceCommentSortField implements SortField {
    CREATED_AT
  }
}
