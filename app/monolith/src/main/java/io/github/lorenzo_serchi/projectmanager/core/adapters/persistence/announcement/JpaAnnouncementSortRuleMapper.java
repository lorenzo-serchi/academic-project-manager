/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement_;

@Dependent
public class JpaAnnouncementSortRuleMapper
    extends JpaAbstractSortRuleMapper<Announcement, AnnouncementCursor> {

  @Inject
  public JpaAnnouncementSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Announcement> announcement,
      @Nonnull AnnouncementCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof AnnouncementSortRule announcementSortRule) {
      return switch (announcementSortRule.sortField()) {
        case CREATED_AT ->
            JpaSortRule.of(
                announcement.get(Announcement_.createdAt),
                cursor.getCreatedAt(),
                announcementSortRule,
                cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Announcement> announcement,
      @Nonnull AnnouncementCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(announcement.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
