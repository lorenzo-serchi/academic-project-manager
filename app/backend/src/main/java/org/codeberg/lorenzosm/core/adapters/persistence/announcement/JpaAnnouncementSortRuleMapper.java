/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSortRule.AnnouncementSortField;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement_;

@Dependent
public class JpaAnnouncementSortRuleMapper extends JpaBaseSortRuleMapper<Announcement> {

  @Override
  protected @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<Announcement> singletonSortRule,
      @Nonnull Root<Announcement> announcement) {
    final SortField sortField = singletonSortRule.sortField();
    if (sortField instanceof AnnouncementSortField announcementSortField) {
      return switch (announcementSortField) {
        case CREATED_AT -> announcement.get(Announcement_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }
}
