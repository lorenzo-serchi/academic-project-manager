/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.announcement;

import static org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.announcementIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.announcementIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.announcementMessageContains;
import static org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.announcementTitleContains;
import static org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.spaceIdIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.announcement.dto.AnnouncementSortRuleDto.AnnouncementSortFieldDto;
import org.codeberg.lorenzosm.core.adapters.rest.announcement.dto.CreateAnnouncementRequest;
import org.codeberg.lorenzosm.core.adapters.rest.announcement.dto.GetAnnouncementRequest;
import org.codeberg.lorenzosm.core.adapters.rest.announcement.dto.ListAnnouncementsRequest;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSortRule;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSortRule.AnnouncementSortField;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.CreateAnnouncementCommand;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.GetAnnouncementQuery;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;
import org.codeberg.lorenzosm.core.domain.model.announcement.exceptions.AnnouncementNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;

@Dependent
class AnnouncementRequestMapper {

  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper<Announcement, AnnouncementCursor> paginationRequestMapper;

  AnnouncementRequestMapper(
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper<Announcement, AnnouncementCursor> paginationRequestMapper) {
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
  }

  @Nonnull
  CreateAnnouncementCommand toCommand(@Nonnull CreateAnnouncementRequest request) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceId::of, SpaceNotFoundException::new);
    return CreateAnnouncementCommand.newBuilder()
        .spaceId(spaceId)
        .title(AnnouncementTitle.of(request.title()))
        .message(AnnouncementMessage.of(request.message()))
        .build();
  }

  @Nonnull
  GetAnnouncementQuery toQuery(@Nonnull GetAnnouncementRequest request) {
    final AnnouncementId announcementId =
        idMapper.toDomainThrowingOnInvalid(
            request.announcementId(), AnnouncementId::of, AnnouncementNotFoundException::new);
    return new GetAnnouncementQuery(announcementId);
  }

  @Nonnull
  Query<Announcement, AnnouncementCursor> toQuery(@Nonnull ListAnnouncementsRequest request) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), AnnouncementCursor.class));

    // map filters
    final SpecificationBuilder<Announcement> filters = SpecificationBuilder.newBuilder();

    if (request.spaceId() != null) {
      final SpaceId spaceId = idMapper.toDomainOrNull(request.spaceId(), SpaceId::of);
      if (spaceId != null) {
        filters.and(spaceIdIs(spaceId));
      }
    }
    if (request.titleContains() != null) {
      filters.and(announcementTitleContains(request.titleContains()));
    }
    if (request.messageContains() != null) {
      filters.and(announcementMessageContains(request.messageContains()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(announcementIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(announcementIsCreatedBefore(request.createdBefore()));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRules<Announcement> sortRules =
          sortRuleMapper.toDomain(
              request.sortRules(), AnnouncementSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Announcement> mapSortRule(
      @Nonnull AnnouncementSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final AnnouncementSortField announcementSortField =
        switch (sortFieldDto) {
          case CREATED_AT -> AnnouncementSortField.CREATED_AT;
        };
    return new AnnouncementSortRule(announcementSortField, sortDirection);
  }
}
