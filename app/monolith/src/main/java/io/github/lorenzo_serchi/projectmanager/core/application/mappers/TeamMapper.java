/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class TeamMapper {

  private final TeamStatusMapper teamStatusMapper;
  private final TeamMemberMapper teamMemberMapper;
  private final AssignmentMapper assignmentMapper;
  private final UserMapper userMapper;
  private final PageMapper pageMapper;

  @Inject
  TeamMapper(
      @Nonnull TeamStatusMapper teamStatusMapper,
      @Nonnull TeamMemberMapper teamMemberMapper,
      @Nonnull AssignmentMapper assignmentMapper,
      @Nonnull UserMapper userMapper,
      @Nonnull PageMapper pageMapper) {
    this.teamStatusMapper = teamStatusMapper;
    this.teamMemberMapper = teamMemberMapper;
    this.assignmentMapper = assignmentMapper;
    this.userMapper = userMapper;
    this.pageMapper = pageMapper;
  }

  /** Map the provided {@code team} to a {@code TeamDto} with non-optional fields set. */
  public @Nonnull TeamDto toSummaryAppDto(@Nonnull Team team, @Nonnull User leaderUser) {
    return toAppDtoBuilder(team, leaderUser).build();
  }

  /**
   * Map the provided {@code team} to a {@code TeamDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * space} if either {@link TeamFetchOptionalField#SPACE_ID SPACE_ID} or {@link
   * TeamFetchOptionalField#SPACE_NAME SPACE_NAME} are in {@code fieldsToInclude}.
   *
   * @throws NullPointerException if:
   *     <ul>
   *       <li>{@code publishingConsent} is {@code null} and {@link
   *           TeamFetchOptionalField#PUBLISHING_CONSENT PUBLISHING_CONSENT} is in {@code
   *           fieldsToInclude}.
   *       <li>{@code teamAssignment} is {@code null} and {@link TeamFetchOptionalField#ASSIGNMENT
   *           ASSIGNMENT} is in {@code fieldsToInclude}.
   *       <li>{@code teamMembers} is {@code null} and {@link TeamFetchOptionalField#MEMBERS
   *           MEMBERS} is in {@code fieldsToInclude}.
   *       <li>{@code domainCapabilities} is {@code null} and {@link
   *           TeamFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}.
   *     </ul>
   */
  public @Nonnull TeamDto toAppDto(
      @Nonnull Team team,
      @Nonnull User leaderUser,
      @Nullable Boolean publishingConsent,
      @Nullable Assignment teamAssignment,
      @Nullable CursoredPage<TeamMemberEntityDto> teamMembers,
      @Nullable TeamCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<TeamFetchOptionalField> fieldsToInclude) {
    final var teamDto = toAppDtoBuilder(team, leaderUser);
    for (TeamFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case PUBLISHING_CONSENT ->
                teamDto.publishingConsent(Objects.requireNonNull(publishingConsent));
            case SPACE_ID -> teamDto.spaceId(team.getSpace().getSpaceId().toString());
            case SPACE_NAME -> teamDto.spaceName(team.getSpace().getName().getText());
            case MEMBERS ->
                teamDto.members(
                    teamMemberMapper.toSummaryAppPageDto(Objects.requireNonNull(teamMembers)));
            case ASSIGNMENT ->
                teamDto.assignment(
                    assignmentMapper.toSummaryAppDto(Objects.requireNonNull(teamAssignment)));
            case CAPABILITIES ->
                teamDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return teamDto.build();
  }

  public @Nonnull TeamDto toSummaryAppDto(@Nonnull TeamEntityDto entityDto) {
    return doToAppDto(entityDto, emptySet());
  }

  public @Nonnull CursoredPageDto<TeamDto> toAppPageDto(
      @Nonnull CursoredPage<TeamEntityDto> entityDtos,
      @Nonnull Set<TeamListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  private @Nonnull TeamDto doToAppDto(
      @Nonnull TeamEntityDto entityDto, @Nonnull Set<TeamListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var teamDto =
        TeamDto.newBuilder()
            .id(entityDto.teamId().toString())
            .leader(userMapper.toSummaryAppDto(entityDto.leader()))
            .membersCount(entityDto.membersCount())
            .status(teamStatusMapper.toAppDto(entityDto.status()))
            .verifiedAt(entityDto.verifiedAt())
            .discoverable(entityDto.discoverable())
            .createdAt(entityDto.createdAt())
            .lastActiveAt(entityDto.lastActiveAt());
    for (TeamListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case PUBLISHING_CONSENT ->
                teamDto.publishingConsent(Objects.requireNonNull(entityDto.publishingConsent()));
            case SPACE_ID ->
                teamDto.spaceId(Objects.requireNonNull(entityDto.spaceId()).toString());
            case SPACE_NAME ->
                teamDto.spaceName(Objects.requireNonNull(entityDto.spaceName()).getText());
            case MEMBERS ->
                teamDto.members(
                    teamMemberMapper.toSummaryAppPageDto(
                        Objects.requireNonNull(entityDto.members())));
            case ASSIGNMENT ->
                teamDto.assignment(
                    entityDto.assignment() != null
                        ? assignmentMapper.toSummaryAppDto(entityDto.assignment())
                        : null);
          };
    }
    return teamDto.build();
  }

  /** Map the provided {@code team} to a {@code TeamDto} Builder with non-optional fields set. */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull Team team, @Nonnull User leaderUser) {
    return TeamDto.newBuilder()
        .id(team.getTeamId().toString())
        .leader(userMapper.toSummaryAppDto(leaderUser))
        .membersCount(team.getMembersCount())
        .status(teamStatusMapper.toAppDto(team.getStatus()))
        .verifiedAt(team.getVerifiedAt())
        .discoverable(team.isDiscoverable())
        .createdAt(team.getCreatedAt())
        .lastActiveAt(team.getLastActiveAt());
  }
}
