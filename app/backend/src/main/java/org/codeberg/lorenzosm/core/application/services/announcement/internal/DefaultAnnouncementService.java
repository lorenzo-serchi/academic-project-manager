/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.announcement.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.CreateAnnouncementCommand;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.GetAnnouncementQuery;
import org.codeberg.lorenzosm.core.application.dto.announcement.out.AnnouncementDto;
import org.codeberg.lorenzosm.core.application.mappers.AnnouncementMapper;
import org.codeberg.lorenzosm.core.application.services.announcement.AnnouncementService;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementFactory;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementRepository;
import org.codeberg.lorenzosm.core.domain.model.announcement.exceptions.AnnouncementNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;

@Dependent
class DefaultAnnouncementService extends AbstractApplicationService<Announcement>
    implements AnnouncementService {

  private final SpaceRepository spaceRepository;
  private final AnnouncementEventPublisher eventPublisher;
  private final AnnouncementMapper announcementMapper;
  private final AnnouncementRepository announcementRepository;
  private final AnnouncementQueryRepository announcementQueryRepository;

  @Inject
  DefaultAnnouncementService(
      @Nonnull AnnouncementQueryRepository announcementQueryRepository,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull AnnouncementEventPublisher eventPublisher,
      @Nonnull AnnouncementMapper announcementMapper,
      @Nonnull AnnouncementRepository announcementRepository) {
    super(announcementQueryRepository);
    this.spaceRepository = spaceRepository;
    this.eventPublisher = eventPublisher;
    this.announcementMapper = announcementMapper;
    this.announcementRepository = announcementRepository;
    this.announcementQueryRepository = announcementQueryRepository;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull AnnouncementDto createAnnouncement(
      @Nonnull CreateAnnouncementCommand createCommand) {
    final Space space =
        spaceRepository
            .findById(createCommand.spaceId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(createCommand.spaceId()));

    final Announcement announcement =
        AnnouncementFactory.initializeAnnouncement(
            space, createCommand.title(), createCommand.message());

    announcementRepository.add(announcement);

    eventPublisher.publish(announcement.extractDomainEvents());

    return announcementMapper.toAppDto(announcement, space);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull AnnouncementDto getAnnouncement(@Nonnull GetAnnouncementQuery query) {
    final Announcement announcement =
        announcementRepository
            .findById(query.announcementId(), LoadStrategy.LOAD_WITH_SPACE)
            .orElseThrow(() -> new AnnouncementNotFoundException(query.announcementId()));
    return announcementMapper.toAppDto(announcement, announcement.getSpace());
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<AnnouncementDto> listAnnouncements(
      @Nonnull Query<Announcement, AnnouncementCursor> query) {
    final CursoredPage<AnnouncementEntityDto> announcements =
        announcementQueryRepository.findAll(query);
    return announcementMapper.toListableAppDtos(announcements);
  }
}
