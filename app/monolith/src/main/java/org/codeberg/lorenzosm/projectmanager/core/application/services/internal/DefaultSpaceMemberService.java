/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.spaceOfStatisticIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.statisticTypeIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.LockType;
import org.codeberg.lorenzosm.projectmanager.common.application.MapPersistenceExceptions;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.application.util.NonNullableUpdate;
import org.codeberg.lorenzosm.projectmanager.common.application.util.NullableUpdate;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Locking;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out.SpaceMemberCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.SpaceMemberMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.query.SpaceMemberQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.SpaceMemberService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.exceptions.SpaceException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.events.SpaceMemberEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.SpaceMemberDomainService;

@Dependent
class DefaultSpaceMemberService extends AbstractApplicationService<SpaceMember>
    implements SpaceMemberService {

  private final Clock clock;
  private final SpaceRepository spaceRepository;
  private final SpaceStatisticRepository spaceStatisticRepository;
  private final UserRepository userRepository;
  private final SpaceMemberEventPublisher eventPublisher;
  private final SpaceMemberMapper spaceMemberMapper;
  private final SpaceMemberDomainService spaceMemberDomainService;
  private final SpaceMemberQueryRepository spaceMemberQueryRepository;
  private final SpaceMemberRepository spaceMemberRepository;

  @Inject
  DefaultSpaceMemberService(
      @Nonnull Clock clock,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull UserRepository userRepository,
      @Nonnull SpaceMemberEventPublisher eventPublisher,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull SpaceMemberDomainService spaceMemberDomainService,
      @Nonnull SpaceMemberQueryRepository spaceMemberQueryRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository) {
    super(spaceMemberRepository);
    this.clock = clock;
    this.spaceRepository = spaceRepository;
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.userRepository = userRepository;
    this.eventPublisher = eventPublisher;
    this.spaceMemberMapper = spaceMemberMapper;
    this.spaceMemberDomainService = spaceMemberDomainService;
    this.spaceMemberQueryRepository = spaceMemberQueryRepository;
    this.spaceMemberRepository = spaceMemberRepository;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceMemberDto createSpaceMember(
      @Nonnull SpaceMemberCreationCommand creationCmd,
      @Nonnull SpaceMemberFetchOptions fetchOptions) {
    final Space space =
        spaceRepository
            .loadById(creationCmd.spaceId())
            .orElseThrow(() -> SpaceException.ofNotFound(creationCmd.spaceId()));
    space.setLoadedStats(
        spaceStatisticRepository.loadAll(
            spaceOfStatisticIs(space).and(statisticTypeIs(SpaceStatisticType.MEMBERS))));
    final User user =
        userRepository
            .loadById(creationCmd.userId())
            .orElseThrow(() -> UserException.ofNotFound(creationCmd.userId()));

    final SpaceMember spaceMember =
        spaceMemberDomainService.joinSpace(
            space,
            user,
            creationCmd.role(),
            creationCmd.activeAdvisoriesLimit(),
            creationCmd.password(),
            clock.instant());

    eventPublisher.publish(spaceMember.extractDomainEvents());

    return constructDto(spaceMember, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceMemberDto updateSpaceMember(
      @Nonnull SpaceMemberUpdateCommand updateCmd, @Nonnull SpaceMemberFetchOptions fetchOptions) {
    final SpaceMember spaceMember = loadSpaceMember(updateCmd.spaceMemberId(), fetchOptions);

    if (updateCmd.leftAt() != null) {
      spaceMemberDomainService.rejoinSpace(spaceMember);
    }
    final NullableUpdate<SpaceMemberAbout> aboutUpdate = updateCmd.about();
    if (aboutUpdate != null) {
      spaceMemberDomainService.changeSpaceMemberAbout(spaceMember, aboutUpdate.get());
    }
    final NonNullableUpdate<Integer> activeAdvisoriesLimitUpdate =
        updateCmd.activeAdvisoriesLimit();
    if (activeAdvisoriesLimitUpdate != null) {
      spaceMemberDomainService.changeAdvisorActiveAdvisoriesLimit(
          spaceMember, activeAdvisoriesLimitUpdate.get());
    }

    eventPublisher.publish(spaceMember.extractDomainEvents());

    return constructDto(spaceMember, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void leaveSpace(@Nonnull SpaceMemberIdExt spaceMemberId) {
    // FIXME [security] space members that have left a space, should not be able to access
    //  space-related resources (e.g., resource creation, assignment requests, team creation,
    //  etc...)
    final SpaceMember spaceMember =
        spaceMemberRepository
            .loadById(spaceMemberId, Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(() -> SpaceMemberException.ofNotFound(spaceMemberId));
    spaceMemberDomainService.leaveSpace(spaceMember, clock.instant());
    eventPublisher.publish(spaceMember.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<SpaceMemberDto> listSpaceMembers(
      @Nonnull SpaceMemberListQuery query) {
    final CursoredPage<SpaceMemberEntityDto> spaceMembers =
        spaceMemberQueryRepository.findAll(query);
    return spaceMemberMapper.toAppPageDto(spaceMembers, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceMemberDto getSpaceMember(@Nonnull SpaceMemberFetchQuery query) {
    final SpaceMember spaceMember = loadSpaceMember(query.spaceMemberId(), query.fetchOptions());
    return constructDto(spaceMember, query.fetchOptions());
  }

  /**
   * Loads the space member alongside its {@code user}, and {@code space} depending on {@code
   * fetchOptions}.
   *
   * @see #constructDto(SpaceMember, SpaceMemberFetchOptions)
   */
  private @Nonnull SpaceMember loadSpaceMember(
      @Nonnull SpaceMemberIdExt spaceMemberId, @Nonnull SpaceMemberFetchOptions fetchOptions) {
    final Set<SpaceMemberLoadableField> fieldsToLoad = new HashSet<>();
    if (fetchOptions.fieldsToInclude().contains(SpaceMemberFetchOptionalField.USER)) {
      fieldsToLoad.add(SpaceMemberLoadableField.USER);
    }
    if (fetchOptions.fieldsToInclude().contains(SpaceMemberFetchOptionalField.SPACE_ID)) {
      fieldsToLoad.add(SpaceMemberLoadableField.SPACE);
    }
    return spaceMemberRepository
        .loadById(spaceMemberId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> SpaceMemberException.ofNotFound(spaceMemberId));
  }

  /**
   * Construct a {@code SpaceMemberDto} from the provided {@code spaceMember} and {@code
   * fetchOptions}.
   *
   * <p><strong>Performance notes</strong>: the {@code spaceMember} is expected to be loaded with
   * its:
   *
   * <ul>
   *   <li>{@code user}.
   *   <li>{@code space} - if {@link SpaceMemberFetchOptionalField#SPACE_ID SPACE_ID} is required in
   *       {@code fetchOptions}.
   * </ul>
   *
   * @see #loadSpaceMember(SpaceMemberIdExt, SpaceMemberFetchOptions)
   */
  private @Nonnull SpaceMemberDto constructDto(
      @Nonnull SpaceMember spaceMember, @Nonnull SpaceMemberFetchOptions fetchOptions) {
    // optionally calculate capabilities
    final SpaceMemberCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(SpaceMemberFetchOptionalField.CAPABILITIES)
            ? doGetCapabilities(spaceMember, fetchOptions.requesterUserId())
            : null;
    return spaceMemberMapper.toAppDto(
        spaceMember, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  private @Nonnull SpaceMemberCapabilities<DomainCapability> doGetCapabilities(
      @Nonnull SpaceMember spaceMember, @Nullable UserIdExt requesterUserId) {
    return new SpaceMemberCapabilities<>(
        spaceMemberDomainService.canChangeAbout(spaceMember),
        spaceMemberDomainService.canChangeActiveAdvisoriesLimit(spaceMember),
        spaceMemberDomainService.canSpaceMemberAdvise(spaceMember));
  }
}
