/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.space.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.space.in.CreateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.in.GetSpaceQuery;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.in.UpdateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.SpaceMapper;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.Space.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.events.SpaceEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.events.SpaceMemberEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;
import org.codeberg.lorenzosm.core.domain.services.SpaceDomainService;
import org.codeberg.lorenzosm.core.domain.services.SpaceMembershipDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Dependent
class DefaultSpaceService extends AbstractApplicationService<Space> implements SpaceService {

  private static final Logger log = LoggerFactory.getLogger(DefaultSpaceService.class);
  private final UserRepository userRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final SpaceMembershipDomainService spaceMemberDomainService;
  private final SpaceMemberEventPublisher spaceMemberEventPublisher;
  private final SpaceRepository spaceRepository;
  private final SpaceQueryRepository spaceQueryRepository;
  private final SpaceDomainService spaceDomainService;
  private final SpaceMapper spaceMapper;
  private final SpaceEventPublisher spaceEventPublisher;

  @Inject
  DefaultSpaceService(
      @Nonnull UserRepository userRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull SpaceMembershipDomainService spaceMemberDomainService,
      @Nonnull SpaceMemberEventPublisher spaceMemberEventPublisher,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceQueryRepository spaceQueryRepository,
      @Nonnull SpaceDomainService spaceDomainService,
      @Nonnull SpaceMapper spaceMapper,
      @Nonnull SpaceEventPublisher spaceEventPublisher) {
    super(spaceQueryRepository);
    this.userRepository = userRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.spaceMemberDomainService = spaceMemberDomainService;
    this.spaceMemberEventPublisher = spaceMemberEventPublisher;
    this.spaceRepository = spaceRepository;
    this.spaceQueryRepository = spaceQueryRepository;
    this.spaceDomainService = spaceDomainService;
    this.spaceMapper = spaceMapper;
    this.spaceEventPublisher = spaceEventPublisher;
  }

  // TODO: [test] [performance] test that this performs exactly 2 queries

  /** {@inheritDoc} */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull SpaceDto createSpace(@Nonnull CreateSpaceCommand createCommand) {
    final User creator =
        userRepository
            .findById(createCommand.creatorId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new UserNotFoundException(createCommand.creatorId()));

    final Space space =
        spaceDomainService.createSpace(
            createCommand.name(),
            createCommand.candidatePassword(),
            createCommand.advisorPassword(),
            createCommand.description(),
            createCommand.locked(),
            createCommand.discoverable());
    final SpaceMember organizer = spaceMemberDomainService.createOrganizer(space, creator);
    space.setOrganizer(organizer);

    spaceRepository.add(space);
    spaceMemberRepository.add(organizer);

    spaceEventPublisher.publish(space.extractDomainEvents());
    spaceMemberEventPublisher.publish(organizer.extractDomainEvents());

    return spaceMapper.toAppDto(space, creator);
  }

  /** {@inheritDoc} */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<SpaceSummaryDto> listSpaces(
      @Nonnull Query<Space, SpaceCursor> query) {
    final CursoredPage<SpaceEntityDto> spaces =
        spaceQueryRepository.findAll(
            query,
            SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
            SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF);
    return spaceMapper.toListableAppDtos(spaces);
  }

  /** {@inheritDoc} */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull SpaceDto getSpace(@Nonnull GetSpaceQuery getQuery) {
    final Space space =
        spaceRepository
            .findById(getQuery.spaceId(), LoadStrategy.LOAD_WITH_ORGANIZER_AND_USER)
            .orElseThrow(() -> new SpaceNotFoundException(getQuery.spaceId()));

    return spaceMapper.toAppDto(space, space.getOrganizer().getUser());
  }

  /** {@inheritDoc} */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull SpaceDto updateSpace(@Nonnull UpdateSpaceCommand updateCommand) {
    final Space space =
        spaceRepository
            .findById(updateCommand.spaceId(), LoadStrategy.LOAD_WITH_ORGANIZER_AND_USER)
            .orElseThrow(() -> new SpaceNotFoundException(updateCommand.spaceId()));

    final Update<SpaceName> nameUpdate = updateCommand.name();
    if (nameUpdate != null) {
      final SpaceName updatedName = nameUpdate.getNonNull();
      space.changeName(updatedName);
    }

    // FIXME: [performance] N+1 -> description is lazy loaded
    final Update<SpaceDescription> spaceDescriptionUpdate = updateCommand.description();
    if (spaceDescriptionUpdate != null) {
      final SpaceDescription updatedDescription = spaceDescriptionUpdate.getNonNull();
      space.changeDescription(updatedDescription);
    }

    final Update<Boolean> lockedUpdate = updateCommand.locked();
    if (lockedUpdate != null) {
      final boolean updatedLocked = lockedUpdate.getNonNull();
      if (updatedLocked) {
        space.lock();
      } else {
        space.unlock();
      }
    }

    final Update<Boolean> discoverableUpdate = updateCommand.discoverable();
    if (discoverableUpdate != null) {
      final boolean updatedDiscoverable = discoverableUpdate.getNonNull();
      if (updatedDiscoverable) {
        space.show();
      } else {
        space.hide();
      }
    }

    spaceEventPublisher.publish(space.extractDomainEvents());

    return spaceMapper.toAppDto(space, space.getOrganizer().getUser());
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public void increaseSpaceMembersCount(@Nonnull SpaceId spaceId) {
    final Space space =
        spaceRepository
            .findById(spaceId, NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(spaceId));
    space.increaseMembersCount();
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public void synchronizeSpaceMembersCount(@Nonnull SpaceId spaceId) {
    final long count = spaceMemberRepository.getSpaceMembersCount(spaceId);
    final Space space =
        spaceRepository
            .findById(spaceId, NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(spaceId));
    space.setSpaceMembersCount(count);
  }

  private @Nullable User attemptFindUserById(@Nonnull UserId userId) {
    final User organizerUser =
        userRepository.findById(userId, NoLoadStrategy.instance()).orElse(null);
    if (organizerUser == null) {
      log.warn("User with id '{}' not found.", userId);
      return null;
    }
    return organizerUser;
  }
}
