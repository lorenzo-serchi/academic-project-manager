/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.spacemember.internal;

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
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.CreateSpaceMemberCommand;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.GetSpaceMemberQuery;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberCursor;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.application.mappers.SpaceMemberMapper;
import org.codeberg.lorenzosm.core.application.services.spacemember.SpaceMemberService;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.events.SpaceMemberEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;
import org.codeberg.lorenzosm.core.domain.services.SpaceMembershipDomainService;

@Dependent
class DefaultSpaceMemberService extends AbstractApplicationService<SpaceMember>
    implements SpaceMemberService {

  private final SpaceRepository spaceRepository;
  private final UserRepository userRepository;
  private final SpaceMemberEventPublisher eventPublisher;
  private final SpaceMemberMapper spaceMemberMapper;
  private final SpaceMembershipDomainService spaceMembershipDomainService;
  private final SpaceMemberQueryRepository spaceMemberQueryRepository;
  private final SpaceMemberRepository spaceMemberRepository;

  @Inject
  DefaultSpaceMemberService(
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull UserRepository userRepository,
      @Nonnull SpaceMemberEventPublisher eventPublisher,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull SpaceMembershipDomainService spaceMembershipDomainService,
      @Nonnull SpaceMemberQueryRepository spaceMemberQueryRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository) {
    super(spaceMemberQueryRepository);
    this.spaceRepository = spaceRepository;
    this.userRepository = userRepository;
    this.eventPublisher = eventPublisher;
    this.spaceMemberMapper = spaceMemberMapper;
    this.spaceMembershipDomainService = spaceMembershipDomainService;
    this.spaceMemberQueryRepository = spaceMemberQueryRepository;
    this.spaceMemberRepository = spaceMemberRepository;
  }

  /** {@inheritDoc} */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull SpaceMemberDto createSpaceMember(
      @Nonnull CreateSpaceMemberCommand createCommand) {
    final Space space =
        spaceRepository
            .findById(createCommand.spaceId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(createCommand.spaceId()));
    final User user =
        userRepository
            .findById(createCommand.userId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new UserNotFoundException(createCommand.userId()));

    final SpaceMember spaceMember =
        spaceMembershipDomainService.joinSpace(
            space,
            user,
            createCommand.role(),
            createCommand.maxAdvisableTasks(),
            createCommand.password());

    eventPublisher.publish(spaceMember.extractDomainEvents());

    spaceMemberRepository.add(spaceMember);

    return spaceMemberMapper.toAppDto(spaceMember, user, space.getSpaceId());
  }

  /** {@inheritDoc} */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<SpaceMemberDto> listSpaceMembers(
      @Nonnull Query<SpaceMember, SpaceMemberCursor> query) {
    final CursoredPage<SpaceMemberEntityDto> spaceMembers =
        spaceMemberQueryRepository.findAll(query);
    return spaceMemberMapper.toListableAppDtos(spaceMembers);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull SpaceMemberDto getSpaceMember(@Nonnull GetSpaceMemberQuery query) {
    final SpaceMember spaceMember =
        spaceMemberRepository
            .findById(query.spaceMemberId(), SpaceMember.LoadStrategy.LOAD_WITH_USER_AND_SPACE)
            .orElseThrow(() -> new SpaceMemberNotFoundException(query.spaceMemberId()));
    return spaceMemberMapper.toAppDto(
        spaceMember, spaceMember.getUser(), spaceMember.getSpace().getSpaceId());
  }
}
