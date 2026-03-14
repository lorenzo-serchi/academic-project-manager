/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Expression;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.ByAnnouncementIdIn;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.ByMessageContains;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.BySpaceIdIn;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.ByTitleContains;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage_;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle_;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@Dependent
public class JpaAnnouncementSpecificationMapper extends JpaBaseSpecificationMapper<Announcement> {

  private final JpaSpaceUtils spaceUtils;
  private final JpaUtils jpaUtils;

  @Inject
  public JpaAnnouncementSpecificationMapper(
      @Nonnull JpaSpaceUtils spaceUtils, @Nonnull JpaUtils jpaUtils) {
    this.spaceUtils = spaceUtils;
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSpecification<Announcement> toJpaSpecification(
      @Nonnull LeafSpecification<Announcement> spec) {
    if (spec instanceof AnnouncementSpecification announcementSpecification) {
      return switch (announcementSpecification) {
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByMessageContains byMessageContains -> toJpa(byMessageContains);
        case ByTitleContains byTitleContains -> toJpa(byTitleContains);
        case ByAnnouncementIdIn byAnnouncementIdIn -> toJpa(byAnnouncementIdIn);
        case BySpaceIdIn bySpaceIdIn -> toJpa(bySpaceIdIn);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (announcement, cq, cb) ->
        cb.greaterThanOrEqualTo(announcement.get(Announcement_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByCreatedBefore s) {
    return (announcement, cq, cb) ->
        cb.lessThan(announcement.get(Announcement_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByMessageContains s) {
    return (announcement, cq, cb) -> {
      final Expression<String> announcementMessage =
          cb.lower(announcement.get(Announcement_.message).get(AnnouncementMessage_.messageText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(announcementMessage, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByTitleContains s) {
    return (announcement, cq, cb) -> {
      final Expression<String> announcementTitle =
          cb.lower(announcement.get(Announcement_.title).get(AnnouncementTitle_.titleText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(announcementTitle, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByAnnouncementIdIn s) {
    return (announcement, cq, cb) -> announcement.get(Announcement_.announcementId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull BySpaceIdIn s) {
    return (announcement, cq, cb) ->
        announcement.join(Announcement_.space).get(Space_.spaceId).in(s.spaceIds());
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (announcement, cq, cb) ->
        announcement
            .get(Announcement_.space)
            .in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }
}
