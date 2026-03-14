/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSortRule;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSortRule.AnnouncementSortField;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement_;

@Dependent
public class JpaAnnouncementSortRuleMapper
    extends JpaBaseSortRuleMapper<Announcement, AnnouncementCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Announcement> fieldSortRule,
      @Nonnull Root<Announcement> announcement) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof AnnouncementSortField announcementSortField) {
      return switch (announcementSortField) {
        case CREATED_AT -> announcement.get(Announcement_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Announcement> sortRule,
      @Nonnull Root<Announcement> announcement,
      @Nonnull AnnouncementCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof
        AnnouncementSortRule(
            AnnouncementSortField sortField,
            SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case CREATED_AT ->
            JpaSortRule.of(
                announcement.get(Announcement_.createdAt),
                cursor.getCreatedAt(),
                sortDirection,
                cb);
      };
    } else {
      return null;
    }
  }
}
