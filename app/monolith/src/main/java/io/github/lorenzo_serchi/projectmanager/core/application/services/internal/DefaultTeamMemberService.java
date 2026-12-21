/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.command.TeamMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.TeamMemberMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TeamMemberQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TeamMemberService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember.TeamMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events.TeamMemberEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TeamMemberDomainService;

@Dependent
public class DefaultTeamMemberService extends AbstractApplicationService<TeamMember>
    implements TeamMemberService {

  private final Clock clock;
  private final TeamMemberRepository teamMemberRepository;
  private final TeamMemberQueryRepository teamMemberQueryRepository;
  private final TeamMemberMapper teamMemberMapper;
  private final TeamMemberDomainService teamMemberDomainService;
  private final TeamMemberEventPublisher eventPublisher;

  @Inject
  public DefaultTeamMemberService(
      @Nonnull Clock clock,
      @Nonnull TeamMemberRepository teamMemberRepository,
      @Nonnull TeamMemberQueryRepository teamMemberQueryRepository,
      @Nonnull TeamMemberMapper teamMemberMapper,
      @Nonnull TeamMemberDomainService teamMemberDomainService,
      @Nonnull TeamMemberEventPublisher eventPublisher) {
    super(teamMemberRepository);
    this.clock = clock;
    this.teamMemberRepository = teamMemberRepository;
    this.teamMemberQueryRepository = teamMemberQueryRepository;
    this.teamMemberMapper = teamMemberMapper;
    this.teamMemberDomainService = teamMemberDomainService;
    this.eventPublisher = eventPublisher;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TeamMemberDto updateTeamMember(
      @Nonnull TeamMemberUpdateCommand updateCmd, @Nonnull TeamMemberFetchOptions fetchOptions) {
    final TeamMember teamMember = loadTeamMember(updateCmd.teamMemberId(), fetchOptions);
    final Instant now = clock.instant();

    final NonNullableUpdate<Boolean> publishingConsentUpdate = updateCmd.publishingConsent();
    if (publishingConsentUpdate != null) {
      teamMemberDomainService.changeTeamMemberPublishingConsent(
          teamMember, publishingConsentUpdate.get(), now);
    }

    eventPublisher.publish(teamMember.extractDomainEvents());

    return constructDto(teamMember, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneTeamMember(@Nonnull TeamMemberIdExt teamMemberId) {
    final TeamMember teamMember =
        teamMemberRepository
            .loadById(
                teamMemberId,
                Loading.with(TeamMemberLoadableField.TEAM)
                    .andWith(TeamMemberLoadableField.SPACE_MEMBER)
                    .lockingWith(LockType.OPTIMISTIC)
                    .build())
            .orElseThrow(() -> TeamMemberException.ofNotFound(teamMemberId));
    teamMemberDomainService.tombstoneTeamMember(teamMember, clock.instant());
    eventPublisher.publish(teamMember.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<TeamMemberDto> listTeamMembers(
      @Nonnull TeamMemberListQuery query) {
    final CursoredPage<TeamMemberEntityDto> teamMembers = teamMemberQueryRepository.findAll(query);
    return teamMemberMapper.toAppPageDto(teamMembers, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TeamMemberDto getTeamMember(@Nonnull TeamMemberFetchQuery query) {
    final TeamMember teamMember = loadTeamMember(query.teamMemberId(), query.fetchOptions());
    return constructDto(teamMember, query.fetchOptions());
  }

  /**
   * Loads the team member alongside its {@code spaceMember} (and its {@code user}), and {@code
   * team} depending on {@code fetchOptions}.
   *
   * @see #constructDto(TeamMember, TeamMemberFetchOptions)
   */
  private @Nonnull TeamMember loadTeamMember(
      @Nonnull TeamMemberIdExt teamMemberId, @Nonnull TeamMemberFetchOptions fetchOptions) {
    final Set<TeamMemberLoadableField> fieldsToLoad =
        new HashSet<>(Set.of(TeamMemberLoadableField.SPACE_MEMBER_USER));
    if (fetchOptions.fieldsToInclude().contains(TeamMemberFetchOptionalField.TEAM_ID)) {
      fieldsToLoad.add(TeamMemberLoadableField.TEAM);
    }
    return teamMemberRepository
        .loadById(teamMemberId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> TeamMemberException.ofNotFound(teamMemberId));
  }

  /**
   * Construct a {@code TeamMemberDto} from the provided {@code teamMember} and {@code
   * fetchOptions}.
   *
   * <p><strong>Performance notes</strong>: the {@code teamMember} is expected to be loaded with
   * its:
   *
   * <ul>
   *   <li>{@code spaceMember} (and its {@code user}).
   *   <li>{@code team} - if {@link TeamMemberFetchOptionalField#TEAM_ID TEAM_ID} is required in
   *       {@code fetchOptions}.
   * </ul>
   *
   * @see #loadTeamMember(TeamMemberIdExt, TeamMemberFetchOptions)
   */
  private @Nonnull TeamMemberDto constructDto(
      @Nonnull TeamMember teamMember, @Nonnull TeamMemberFetchOptions fetchOptions) {
    // optionally calculate capabilities
    final TeamMemberCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(TeamMemberFetchOptionalField.CAPABILITIES)
            ? doGetCapabilities(teamMember, fetchOptions.requesterUserId())
            : null;
    return teamMemberMapper.toAppDto(
        teamMember, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  private @Nonnull TeamMemberCapabilities<DomainCapability> doGetCapabilities(
      @Nonnull TeamMember teamMember, @Nullable UserIdExt userId) {
    return new TeamMemberCapabilities<>(
        teamMemberDomainService.canGivePublishingConsent(teamMember),
        teamMemberDomainService.canWithholdPublishingConsent(teamMember));
  }
}
