/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.inboxentry.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record InboxEntrySortRule(
    @Nonnull InboxEntrySortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum InboxEntrySortField implements SortField {
    CREATED_AT,
  }
}
