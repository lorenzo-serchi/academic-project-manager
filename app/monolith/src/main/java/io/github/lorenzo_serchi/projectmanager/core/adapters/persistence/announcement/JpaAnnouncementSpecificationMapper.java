/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Expression;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.ByCreatedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.ByCreatedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.ByMessageContains;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.ByTitleContains;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement_;

@ApplicationScoped
public class JpaAnnouncementSpecificationMapper
    extends JpaBaseSpecificationMapper<Announcement, Long> {

  private final JpaUtils jpaUtils;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaAnnouncementSpecificationMapper(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Announcement.class);
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected final @Nonnull JpaSpecification<Announcement> toJpaSpecification(
      @Nonnull LeafSpecification<Announcement> spec) {
    if (spec instanceof AnnouncementSpecification announcementSpecification) {
      return switch (announcementSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByTitleContains byTitleContains -> toJpa(byTitleContains);
        case ByMessageContains byMessageContains -> toJpa(byMessageContains);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByIdIn s) {
    return (announcement, cb, ctx) -> announcement.get(Announcement_.announcementId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByTombstoned s) {
    return (announcement, cb, ctx) ->
        s.value()
            ? announcement.get(Announcement_.tombstonedAt).isNotNull()
            : announcement.get(Announcement_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByTitleContains s) {
    return (announcement, cb, ctx) -> {
      final Expression<String> announcementTitle =
          cb.lower(announcement.get(Announcement_.title).get(AnnouncementTitle_.titleText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(announcementTitle, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByMessageContains s) {
    return (announcement, cb, ctx) -> {
      final Expression<String> announcementMessage =
          cb.lower(announcement.get(Announcement_.message).get(AnnouncementMessage_.messageText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(announcementMessage, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (announcement, cb, ctx) ->
        cb.greaterThanOrEqualTo(announcement.get(Announcement_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull ByCreatedBefore s) {
    return (announcement, cb, ctx) ->
        cb.lessThan(announcement.get(Announcement_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Announcement> toJpa(@Nonnull BySpace s) {
    return (announcement, cb, ctx) ->
        announcement
            .get(Announcement_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }
}
