/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record TopicSortRule(@Nonnull TopicSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum TopicSortField implements SortField {
    LAST_ACTIVE_AT,
    CREATED_AT
  }
}
