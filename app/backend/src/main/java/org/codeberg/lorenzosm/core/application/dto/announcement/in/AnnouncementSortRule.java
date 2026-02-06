/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.announcement.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;

public record AnnouncementSortRule(
    @Nonnull AnnouncementSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Announcement> {

  public enum AnnouncementSortField implements SortField {
    CREATED_AT,
  }
}
