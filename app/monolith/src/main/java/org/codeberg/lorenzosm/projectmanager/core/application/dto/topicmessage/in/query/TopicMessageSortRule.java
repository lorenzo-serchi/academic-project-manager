/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record TopicMessageSortRule(
    @Nonnull TopicMessageSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum TopicMessageSortField implements SortField {
    CREATED_AT
  }
}
