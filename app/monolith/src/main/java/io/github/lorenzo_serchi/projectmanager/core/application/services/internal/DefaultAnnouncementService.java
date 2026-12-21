/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.spaceOfStatisticIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.statisticTypeIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.AnnouncementMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.AnnouncementQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AnnouncementEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AnnouncementService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement.AnnouncementLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.AnnouncementDomainService;

@Dependent
class DefaultAnnouncementService extends AbstractApplicationService<Announcement>
    implements AnnouncementService {

  private final Clock clock;
  private final SpaceRepository spaceRepository;
  private final SpaceStatisticRepository spaceStatisticRepository;
  private final AnnouncementDomainService announcementDomainService;
  private final AnnouncementEventPublisher eventPublisher;
  private final AnnouncementMapper announcementMapper;
  private final AnnouncementRepository announcementRepository;
  private final AnnouncementQueryRepository announcementQueryRepository;

  @Inject
  DefaultAnnouncementService(
      @Nonnull Clock clock,
      @Nonnull AnnouncementQueryRepository announcementQueryRepository,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull AnnouncementDomainService announcementDomainService,
      @Nonnull AnnouncementEventPublisher eventPublisher,
      @Nonnull AnnouncementMapper announcementMapper,
      @Nonnull AnnouncementRepository announcementRepository) {
    super(announcementRepository);
    this.clock = clock;
    this.spaceRepository = spaceRepository;
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.announcementDomainService = announcementDomainService;
    this.eventPublisher = eventPublisher;
    this.announcementMapper = announcementMapper;
    this.announcementRepository = announcementRepository;
    this.announcementQueryRepository = announcementQueryRepository;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull AnnouncementDto createAnnouncement(
      @Nonnull AnnouncementCreationCommand creationCmd,
      @Nonnull AnnouncementFetchOptions fetchOptions) {
    final Space space =
        spaceRepository
            .loadById(creationCmd.spaceId())
            .orElseThrow(() -> SpaceException.ofNotFound(creationCmd.spaceId()));
    space.setLoadedStats(
        spaceStatisticRepository.loadAll(
            spaceOfStatisticIs(space).and(statisticTypeIs(SpaceStatisticType.ANNOUNCEMENTS))));

    final Announcement announcement =
        announcementDomainService.createAnnouncement(
            space, creationCmd.title(), creationCmd.message(), clock.instant());

    eventPublisher.publish(announcement.extractDomainEvents());

    return constructDto(announcement, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull AnnouncementDto updateAnnouncement(
      @Nonnull AnnouncementUpdateCommand updateCmd,
      @Nonnull AnnouncementFetchOptions fetchOptions) {
    final Announcement announcement =
        announcementRepository
            .loadById(updateCmd.announcementId())
            .orElseThrow(() -> AnnouncementException.ofNotFound(updateCmd.announcementId()));
    final Instant now = clock.instant();

    final NonNullableUpdate<AnnouncementTitle> titleUpdate = updateCmd.title();
    if (titleUpdate != null) {
      announcementDomainService.changeAnnouncementTitle(announcement, titleUpdate.get(), now);
    }
    final NonNullableUpdate<AnnouncementMessage> messageUpdate = updateCmd.message();
    if (messageUpdate != null) {
      announcementDomainService.changeAnnouncementMessage(announcement, messageUpdate.get(), now);
    }

    eventPublisher.publish(announcement.extractDomainEvents());

    return constructDto(announcement, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneAnnouncement(@Nonnull AnnouncementIdExt announcementId) {
    final Announcement announcement =
        announcementRepository
            .loadById(
                announcementId,
                Loading.with(AnnouncementLoadableField.SPACE)
                    .lockingWith(LockType.OPTIMISTIC)
                    .build())
            .orElseThrow(() -> AnnouncementException.ofNotFound(announcementId));
    announcementDomainService.tombstoneAnnouncement(announcement, clock.instant());
    eventPublisher.publish(announcement.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull AnnouncementDto getAnnouncement(@Nonnull AnnouncementFetchQuery query) {
    final Announcement announcement =
        announcementRepository
            .loadById(query.announcementId())
            .orElseThrow(() -> AnnouncementException.ofNotFound(query.announcementId()));
    return constructDto(announcement, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<AnnouncementDto> listAnnouncements(
      @Nonnull AnnouncementListQuery query) {
    final CursoredPage<AnnouncementEntityDto> announcements =
        announcementQueryRepository.findAll(query);
    return announcementMapper.toAppPageDto(announcements);
  }

  private @Nonnull AnnouncementDto constructDto(
      @Nonnull Announcement announcement, @Nonnull AnnouncementFetchOptions fetchOptions) {
    final AnnouncementCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(AnnouncementFetchOptionalField.CAPABILITIES)
            ? getCapabilities(announcement)
            : null;
    return announcementMapper.toAppDto(
        announcement, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  private @Nonnull AnnouncementCapabilities<DomainCapability> getCapabilities(
      @Nonnull Announcement announcement) {
    return new AnnouncementCapabilities<>(
        announcementDomainService.canChangeAnnouncementTitle(announcement),
        announcementDomainService.canChangeAnnouncementMessage(announcement),
        announcementDomainService.canTombstone(announcement));
  }
}
