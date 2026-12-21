/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;

@ApplicationScoped
public class TeamMemberMapper {

  private final UserMapper userMapper;
  private final PageMapper pageMapper;

  public TeamMemberMapper(@Nonnull UserMapper userMapper, @Nonnull PageMapper pageMapper) {
    this.userMapper = userMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code teamMember} to a {@code TeamMemberDto} with non-optional fields set.
   *
   * <p><strong>Performance note</strong>: the {@code teamMember} is expected to be loaded with its
   * {@code spaceMember} (and {@code user}).
   */
  public @Nonnull TeamMemberDto toSummaryAppDto(@Nonnull TeamMember teamMember) {
    return toAppDtoBuilder(teamMember).build();
  }

  /**
   * Map the provided {@code teamMember} to a {@code TeamMemberDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance note</strong>: the {@code teamMember} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code spaceMember} (and {@code user}).
   *   <li>{@code team} if {@link TeamMemberFetchOptionalField#TEAM_ID TEAM_ID} is in {@code
   *       fieldsToInclude}.
   * </ul>
   *
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and {@link
   *     TeamMemberFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}.
   */
  public @Nonnull TeamMemberDto toAppDto(
      @Nonnull TeamMember teamMember,
      @Nullable TeamMemberCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<TeamMemberFetchOptionalField> fieldsToInclude) {
    final var teamMemberDto = toAppDtoBuilder(teamMember);
    for (TeamMemberFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case TEAM_ID -> teamMemberDto.teamId(teamMember.getTeam().getTeamId().toString());
            case CAPABILITIES ->
                teamMemberDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return teamMemberDto.build();
  }

  public @Nonnull CursoredPageDto<TeamMemberDto> toSummaryAppPageDto(
      @Nonnull CursoredPage<TeamMemberEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::doToSummaryAppDto);
  }

  public @Nonnull CursoredPageDto<TeamMemberDto> toAppPageDto(
      @Nonnull CursoredPage<TeamMemberEntityDto> entityDtos,
      @Nonnull Set<TeamMemberListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  private @Nonnull TeamMemberDto doToSummaryAppDto(@Nonnull TeamMemberEntityDto entityDto) {
    return doToAppDto(entityDto, emptySet());
  }

  private @Nonnull TeamMemberDto doToAppDto(
      @Nonnull TeamMemberEntityDto entityDto,
      @Nonnull Set<TeamMemberListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var teamMemberDto =
        TeamMemberDto.newBuilder()
            .id(entityDto.teamMemberId().toString())
            .user(userMapper.toSummaryAppDto(entityDto.user()))
            .leader(entityDto.leader())
            .publishingConsent(entityDto.publishingConsent())
            .createdAt(entityDto.createdAt());
    for (TeamMemberListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case TEAM_ID ->
                teamMemberDto.teamId(Objects.requireNonNull(entityDto.teamId()).toString());
          };
    }
    return teamMemberDto.build();
  }

  /**
   * Map the provided {@code teamMember} to a {@code TeamMemberDto} Builder with non-optional fields
   * set.
   *
   * <p><strong>Performance note</strong>: the {@code teamMember} is expected to be loaded with its
   * {@code spaceMember} (and {@code user}).
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull TeamMember teamMember) {
    return TeamMemberDto.newBuilder()
        .id(teamMember.getTeamMemberId().toString())
        .user(userMapper.toSummaryAppDto(teamMember.asSpaceMember().getUser()))
        .leader(teamMember.isLeader())
        .publishingConsent(teamMember.getPublishingConsent())
        .createdAt(teamMember.getCreatedAt());
  }
}
