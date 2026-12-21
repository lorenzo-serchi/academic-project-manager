/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.spaceIdOfStatisticIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.spaceOfStatisticIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.statisticCategoryIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.statisticTypeIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Locking;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilitiesFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilityCategory;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities.MembershipCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities.UpdateCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacestatistic.in.SpaceStatisticsFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.SpaceMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.SpaceStatisticsMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.SpaceQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space.SpaceLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpacePreferences;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events.SpaceEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistics;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.AnnouncementDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.FaqDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.LabelDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.SpaceDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.SpaceMemberDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TaskDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TeamDomainService;

@Dependent
class DefaultSpaceService extends AbstractApplicationService<Space> implements SpaceService {

  private final Clock clock;
  private final UserRepository userRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final LabelDomainService labelDomainService;
  private final TaskDomainService taskDomainService;
  private final TeamDomainService teamDomainService;
  private final AnnouncementDomainService announcementDomainService;
  private final FaqDomainService faqDomainService;
  private final SpaceRepository spaceRepository;
  private final SpaceStatisticRepository spaceStatisticRepository;
  private final SpaceQueryRepository spaceQueryRepository;
  private final SpaceDomainService spaceDomainService;
  private final SpaceMemberDomainService spaceMemberDomainService;
  private final SpaceMapper spaceMapper;
  private final SpaceStatisticsMapper spaceStatisticsMapper;
  private final SpaceEventPublisher eventPublisher;

  @Inject
  DefaultSpaceService(
      @Nonnull Clock clock,
      @Nonnull UserRepository userRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull LabelDomainService labelDomainService,
      @Nonnull TaskDomainService taskDomainService,
      @Nonnull TeamDomainService teamDomainService,
      @Nonnull AnnouncementDomainService announcementDomainService,
      @Nonnull FaqDomainService faqDomainService,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull SpaceQueryRepository spaceQueryRepository,
      @Nonnull SpaceDomainService spaceDomainService,
      @Nonnull SpaceMemberDomainService spaceMemberDomainService1,
      @Nonnull SpaceMapper spaceMapper,
      @Nonnull SpaceStatisticsMapper spaceStatisticsMapper,
      @Nonnull SpaceEventPublisher eventPublisher) {
    super(spaceRepository);
    this.clock = clock;
    this.userRepository = userRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.labelDomainService = labelDomainService;
    this.taskDomainService = taskDomainService;
    this.teamDomainService = teamDomainService;
    this.announcementDomainService = announcementDomainService;
    this.faqDomainService = faqDomainService;
    this.spaceRepository = spaceRepository;
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.spaceQueryRepository = spaceQueryRepository;
    this.spaceDomainService = spaceDomainService;
    this.spaceMemberDomainService = spaceMemberDomainService1;
    this.spaceMapper = spaceMapper;
    this.spaceStatisticsMapper = spaceStatisticsMapper;
    this.eventPublisher = eventPublisher;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceDto createSpace(
      @Nonnull SpaceCreationCommand creationCmd, @Nonnull SpaceFetchOptions fetchOptions) {
    final User creator =
        userRepository
            .loadById(creationCmd.creatorId())
            .orElseThrow(() -> UserException.ofNotFound(creationCmd.creatorId()));

    final Space space =
        spaceDomainService.createSpace(
            creationCmd.name(),
            creationCmd.candidatePassword(),
            creationCmd.advisorPassword(),
            creationCmd.description(),
            creationCmd.locked(),
            creationCmd.discoverable(),
            SpacePreferences.ofDefault(), // TODO [feature] expose this in SpaceCreationCommand
            creator,
            clock.instant());

    eventPublisher.publish(space.extractDomainEvents());

    return constructDto(space, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceDto updateSpace(
      @Nonnull SpaceUpdateCommand updateCommand, @Nonnull SpaceFetchOptions fetchOptions) {
    final Space space = loadSpace(updateCommand.spaceId(), fetchOptions);

    final NonNullableUpdate<SpaceName> nameUpdate = updateCommand.name();
    if (nameUpdate != null) {
      spaceDomainService.changeSpaceName(space, nameUpdate.get());
    }
    final NonNullableUpdate<SpaceDescription> spaceDescriptionUpdate = updateCommand.description();
    if (spaceDescriptionUpdate != null) {
      spaceDomainService.changeSpaceDescription(space, spaceDescriptionUpdate.get());
    }
    final NonNullableUpdate<Boolean> lockedUpdate = updateCommand.locked();
    if (lockedUpdate != null) {
      spaceDomainService.changeSpaceLockedStatus(space, lockedUpdate.get());
    }
    final NonNullableUpdate<Boolean> discoverableUpdate = updateCommand.discoverable();
    if (discoverableUpdate != null) {
      spaceDomainService.changeSpaceDiscoverableStatus(space, discoverableUpdate.get());
    }

    eventPublisher.publish(space.extractDomainEvents());

    return constructDto(space, fetchOptions);
  }

  @Override
  public void tombstoneSpace(@Nonnull SpaceIdExt spaceId) {
    final Space space =
        spaceRepository
            .loadById(spaceId, Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(() -> SpaceException.ofNotFound(spaceId));
    // FIXME [deletion] any other logic needs to check if the space was deleted
    spaceDomainService.tombstoneSpace(space, clock.instant());
    eventPublisher.publish(space.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<SpaceDto> listSpaces(@Nonnull SpaceListQuery query) {
    final CursoredPage<SpaceEntityDto> spaces = spaceQueryRepository.findAll(query);
    return spaceMapper.toAppPageDto(spaces, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceDto getSpace(@Nonnull SpaceFetchQuery query) {
    final Space space = loadSpace(query.spaceId(), query.fetchOptions());
    return constructDto(space, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceCapabilities<DomainCapability> getSpaceDomainCapabilities(
      @Nonnull SpaceCapabilitiesFetchQuery query) {
    final Space space =
        spaceRepository
            .loadById(query.spaceId())
            .orElseThrow(() -> SpaceException.ofNotFound(query.spaceId()));
    return doGetDomainCapabilities(space, query.userId(), query.capabilityCategoriesToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull SpaceStatisticsDto getSpaceStatistics(@Nonnull SpaceStatisticsFetchQuery query) {
    final SpaceStatistics spaceStatistics =
        SpaceStatistics.of(
            spaceStatisticRepository.loadAll(
                spaceIdOfStatisticIs(query.spaceId())
                    .and(statisticCategoryIsIn(query.categoriesToInclude()))));
    return spaceStatisticsMapper.toAppDto(spaceStatistics, query.categoriesToInclude());
  }

  /**
   * Loads the space alongside its {@code organizer} and/or {@code statistics} based on {@code
   * fetchOptions}.
   *
   * <p><strong>Performance note</strong>: 1 query is performed.
   *
   * @see #constructDto(Space, SpaceFetchOptions)
   */
  private @Nonnull Space loadSpace(
      @Nonnull SpaceIdExt spaceId, @Nonnull SpaceFetchOptions fetchOptions) {
    final Set<SpaceLoadableField> fieldsToLoad = new HashSet<>();
    if (fetchOptions.fieldsToInclude().contains(SpaceFetchOptionalField.ORGANIZER)) {
      fieldsToLoad.add(SpaceLoadableField.ORGANIZER_USER);
    }
    if (fetchOptions.fieldsToInclude().stream()
        .anyMatch(
            fieldToInclude ->
                switch (fieldToInclude) {
                  case ANNOUNCEMENT_STATS,
                      LABEL_STATS,
                      MEMBER_STATS,
                      FAQ_STATS,
                      TASK_STATS,
                      TEAM_STATS,
                      ASSIGNMENT_STATS ->
                      true;
                  default -> false;
                })) {
      fieldsToLoad.add(SpaceLoadableField.STATISTICS);
    }
    return spaceRepository
        .loadById(spaceId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> SpaceException.ofNotFound(spaceId));
  }

  /**
   * Constructs a {@code SpaceDto} from the provided {@code space} and {@code fetchOptions}.
   *
   * <p><strong>Performance notes</strong>: {@code space} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code organizer} (and its {@code user}) if {@link SpaceFetchOptionalField#ORGANIZER
   *       ORGANIZER} is requested in {@code fetchOptions}.
   *   <li>{@code statistics} if any statistic is in {@code fieldsToInclude}.
   * </ul>
   *
   * <p>0-4 queries are performed if any capability is requested in {@code fetchOptions}.
   *
   * @see #loadSpace(SpaceIdExt, SpaceFetchOptions)
   */
  private @Nonnull SpaceDto constructDto(
      @Nonnull Space space, @Nonnull SpaceFetchOptions fetchOptions) {
    final SpaceCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().stream().anyMatch(SpaceFetchOptionalField::isCapability)
            ? doGetDomainCapabilities(
                space,
                fetchOptions.requesterUserId(),
                fetchOptions.fieldsToInclude().stream()
                    .map(SpaceCapabilityCategory::fromFetchOptionalField)
                    .flatMap(Optional::stream)
                    .collect(Collectors.toSet()))
            : null;
    final SpaceMember requesterAsSpaceMember =
        fetchOptions.fieldsToInclude().contains(SpaceFetchOptionalField.MEMBERSHIP)
                && fetchOptions.requesterUserId() != null
            ? spaceMemberRepository
                .loadBy(
                    spaceOfTheSpaceMemberIs(space)
                        .and(spaceMemberUserIdIs(fetchOptions.requesterUserId())),
                    Loading.with(SpaceMemberLoadableField.USER).build())
                .orElse(null)
            : null;
    return spaceMapper.toAppDto(
        space, requesterAsSpaceMember, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  /** <strong>Performance note</strong>: 0-4 queries are performed. */
  private @Nonnull SpaceCapabilities<DomainCapability> doGetDomainCapabilities(
      @Nonnull Space space,
      @Nullable UserIdExt userId,
      @Nonnull Set<SpaceCapabilityCategory> capabilityCategoriesToInclude) {

    // load the user and space member
    final SpaceMember userAsSpaceMember;
    final User user;
    if (userId != null
        && (capabilityCategoriesToInclude.stream()
            .anyMatch(
                f ->
                    f == SpaceCapabilityCategory.MEMBERSHIP
                        || f == SpaceCapabilityCategory.TASK
                        || f == SpaceCapabilityCategory.TEAM))) {
      userAsSpaceMember =
          spaceMemberRepository
              .loadBy(
                  spaceMemberUserIdIs(userId).and(spaceOfTheSpaceMemberIs(space)),
                  Loading.with(SpaceMemberLoadableField.USER)
                      .andWith(SpaceMemberLoadableField.SPACE)
                      .build())
              .orElse(null);
      user =
          userAsSpaceMember != null
              ? userAsSpaceMember.getUser()
              : userRepository.loadById(userId).orElse(null);
    } else {
      userAsSpaceMember = null;
      user = null;
    }

    // load the necessary space statistics
    final Set<SpaceStatisticType> requiredStatisticTypes =
        capabilityCategoriesToInclude.stream()
            .map(
                f ->
                    switch (f) {
                      case MEMBERSHIP -> SpaceStatisticType.MEMBERS;
                      case LABEL -> SpaceStatisticType.LABELS;
                      case ANNOUNCEMENT -> SpaceStatisticType.ANNOUNCEMENTS;
                      case TEAM -> SpaceStatisticType.TOTAL_TEAMS;
                      case FAQ -> SpaceStatisticType.TOTAL_FAQS;
                      default -> null;
                    })
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    space.setLoadedStats(
        spaceStatisticRepository.loadAll(
            spaceOfStatisticIs(space).and(statisticTypeIsIn(requiredStatisticTypes))));

    // construct the capabilities
    return new SpaceCapabilities<DomainCapability>(
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.MEMBERSHIP)
            ? new MembershipCapabilities<>(
                spaceMemberDomainService.canUserJoinSpace(space, user),
                spaceMemberDomainService.canSpaceMemberRejoinSpace(userAsSpaceMember),
                spaceMemberDomainService.canSpaceMemberLeaveSpace(userAsSpaceMember))
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.UPDATE)
            ? new UpdateCapabilities<>(
                spaceDomainService.canChangeCandidatePasswordOfSpace(space),
                spaceDomainService.canChangeAdvisorPasswordOfSpace(space),
                spaceDomainService.canChangeNameOfSpace(space),
                spaceDomainService.canChangeDescriptionSpace(space),
                spaceDomainService.canLockSpace(space),
                spaceDomainService.canUnlockSpace(space),
                spaceDomainService.canShowSpace(space),
                spaceDomainService.canHideSpace(space),
                spaceDomainService.canTombstoneSpace(space))
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.LABEL)
            ? labelDomainService.canCreateLabel(space, null)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.TASK)
            ? taskDomainService.canCreateDraftedTask(userAsSpaceMember)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.TASK)
            ? taskDomainService.canCreateNonDraftedTask(userAsSpaceMember)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.TEAM)
            ? teamDomainService.canCreateTeam(userAsSpaceMember)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.ANNOUNCEMENT)
            ? announcementDomainService.canCreateAnnouncement(space)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.FAQ)
            ? faqDomainService.canCreateFaq(space)
            : null);
  }
}
