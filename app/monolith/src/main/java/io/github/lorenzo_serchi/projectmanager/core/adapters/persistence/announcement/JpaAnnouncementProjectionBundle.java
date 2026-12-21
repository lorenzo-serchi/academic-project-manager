/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementSortRule.AnnouncementSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AnnouncementEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;

@ApplicationScoped
public class JpaAnnouncementProjectionBundle
    implements JpaProjectionBundle<
        Announcement,
        AnnouncementEntityDto,
        AnnouncementCursor,
        JpaBasicProjection,
        ListOptionalField,
        AnnouncementListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_KEY = "announcement_id";
  private static final String ANNOUNCEMENT_ID_KEY = "announcement_announcementId";
  private static final String SPACE_ID_KEY = "announcement_spaceId";
  private static final String TITLE_KEY = "announcement_title";
  private static final String MESSAGE_KEY = "announcement_message";
  private static final String CREATED_AT_KEY = "announcement_createdAt";
  private static final String MODIFIED_AT_KEY = "announcement_modifiedAt";

  private final Clock clock;

  @Inject
  public JpaAnnouncementProjectionBundle(@Nonnull Clock clock) {
    this.clock = clock;
  }

  @Override
  public @Nonnull JpaProjector<
          Announcement, AnnouncementListQuery, ListOptionalField, JpaBasicProjection>
      getProjector() {
    return (announcement, query, optionalFieldsJob, ctx) -> {
      final Join<Announcement, Space> announcementSpace =
          ctx.join(announcement, Announcement_.space);
      return JpaBasicProjection.newBuilder()
          .addSelections(
              announcement.get(AbstractBaseEntity_.id).alias(DB_ID_KEY),
              announcement.get(Announcement_.announcementId).alias(ANNOUNCEMENT_ID_KEY),
              announcementSpace.get(Space_.spaceId).alias(SPACE_ID_KEY),
              announcement.get(Announcement_.title).alias(TITLE_KEY),
              announcement.get(Announcement_.message).alias(MESSAGE_KEY),
              announcement.get(Announcement_.createdAt).alias(CREATED_AT_KEY),
              announcement.get(Announcement_.modifiedAt).alias(MODIFIED_AT_KEY))
          .build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<AnnouncementEntityDto> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new AnnouncementEntityDto(
            proj.get(DB_ID_KEY, Long.class, tuple),
            proj.get(ANNOUNCEMENT_ID_KEY, AnnouncementIdExt.class, tuple),
            proj.get(SPACE_ID_KEY, SpaceIdExt.class, tuple),
            proj.get(TITLE_KEY, AnnouncementTitle.class, tuple),
            proj.get(MESSAGE_KEY, AnnouncementMessage.class, tuple),
            proj.get(CREATED_AT_KEY, Instant.class, tuple),
            proj.get(MODIFIED_AT_KEY, Instant.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<AnnouncementCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        AnnouncementCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_KEY, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_KEY, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(AnnouncementSortField.CREATED_AT)),
            clock.instant());
  }
}
