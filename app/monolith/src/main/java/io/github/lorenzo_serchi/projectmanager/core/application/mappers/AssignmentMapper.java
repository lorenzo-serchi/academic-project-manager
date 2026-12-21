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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AssignmentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class AssignmentMapper {

  private final AssignmentStatusMapper assignmentStatusMapper;
  private final TeamMapper teamMapper;
  private final TaskMapper taskMapper;
  private final SpaceMemberMapper spaceMemberMapper;
  private final AssignmentScoreMapper assignmentScoreMapper;
  private final LabelMapper labelMapper;
  private final PageMapper pageMapper;

  @Inject
  AssignmentMapper(
      @Nonnull AssignmentStatusMapper assignmentStatusMapper,
      @Nonnull TeamMapper teamMapper,
      @Nonnull TaskMapper taskMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull AssignmentScoreMapper assignmentScoreMapper,
      @Nonnull LabelMapper labelMapper,
      @Nonnull PageMapper pageMapper) {
    this.assignmentStatusMapper = assignmentStatusMapper;
    this.teamMapper = teamMapper;
    this.taskMapper = taskMapper;
    this.spaceMemberMapper = spaceMemberMapper;
    this.assignmentScoreMapper = assignmentScoreMapper;
    this.labelMapper = labelMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code assignment} to an {@code AssignmentDto} with non-optional fields set.
   */
  public @Nonnull AssignmentDto toSummaryAppDto(@Nonnull Assignment assignment) {
    return toAppDtoBuilder(assignment).build();
  }

  /**
   * Map the provided {@code assignment} to an {@code AssignmentDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the {@code assignment} is expected to be loaded with
   * its:
   *
   * <ul>
   *   <li>{@code space} - if {@link AssignmentFetchOptionalField#SPACE_ID SPACE_ID} or {@link
   *       AssignmentFetchOptionalField#SPACE_NAME SPACE_NAME} is in {@code fieldsToInclude}.
   *   <li>{@code team} - if {@link AssignmentFetchOptionalField#TEAM TEAM} is in {@code
   *       fieldsToInclude}.
   *   <li>{@code task} - if {@link AssignmentFetchOptionalField#TASK TASK} is in {@code
   *       fieldsToInclude}.
   * </ul>
   *
   * @throws NullPointerException if:
   *     <ul>
   *       <li>{@code teamLeaderUser} is {@code null} and {@link AssignmentFetchOptionalField#TEAM
   *           TEAM} is in {@code fieldsToInclude}
   *       <li>{@code assignmentSpace} is {@code null} and {@link
   *           AssignmentFetchOptionalField#SPACE_NAME SPACE_NAME} is in {@code fieldsToInclude}
   *       <li>{@code assignedAdvisors} is {@code null} and {@link
   *           AssignmentFetchOptionalField#ADVISORS ADVISORS} is in {@code fieldsToInclude}
   *       <li>{@code assignmentLabels} is {@code null} and {@link
   *           AssignmentFetchOptionalField#LABELS LABELS} is in {@code fieldsToInclude}
   *       <li>{@code domainCapabilities} is {@code null} and {@link
   *           AssignmentFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   *     </ul>
   */
  public @Nonnull AssignmentDto toAppDto(
      @Nonnull Assignment assignment,
      @Nullable User teamLeaderUser,
      @Nullable CursoredPage<SpaceMemberEntityDto> assignedAdvisors,
      @Nullable CursoredPage<LabelEntityDto> assignmentLabels,
      @Nullable AssignmentCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<AssignmentFetchOptionalField> fieldsToInclude) {
    final var assignmentDto = toAppDtoBuilder(assignment);
    for (AssignmentFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case SPACE_ID -> assignmentDto.spaceId(assignment.getSpace().getSpaceId().toString());
            case SPACE_NAME -> assignmentDto.spaceName(assignment.getSpace().getName().getText());
            case TEAM ->
                assignmentDto.team(
                    teamMapper.toSummaryAppDto(
                        assignment.getTeam(), Objects.requireNonNull(teamLeaderUser)));
            case ADVISORS ->
                assignmentDto.advisors(
                    spaceMemberMapper.toAppPageDto(
                        Objects.requireNonNull(assignedAdvisors),
                        Set.of(SpaceMemberListOptionalField.USER)));
            case TASK -> assignmentDto.task(taskMapper.toSummaryAppDto(assignment.getTask()));
            case LABELS ->
                assignmentDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(assignmentLabels)));
            case CAPABILITIES ->
                assignmentDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return assignmentDto.build();
  }

  public @Nonnull CursoredPageDto<AssignmentDto> toAppPageDto(
      @Nonnull CursoredPage<AssignmentEntityDto> entityDtos,
      @Nonnull Set<AssignmentListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> toAppDto(entityDto, fieldsToInclude));
  }

  /**
   * Map the provided {@code entityDto} to an {@code AssignmentDto} with non-optional fields set.
   */
  public @Nonnull AssignmentDto toSummaryAppDto(@Nonnull AssignmentEntityDto entityDto) {
    return toAppDto(entityDto, emptySet());
  }

  private @Nonnull AssignmentDto toAppDto(
      @Nonnull AssignmentEntityDto entityDto,
      @Nonnull Set<AssignmentListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var assignmentDto =
        AssignmentDto.newBuilder()
            .id(entityDto.assignmentId().toString())
            .progress(entityDto.progress().getPercentage())
            .endedAt(entityDto.endedAt())
            .score(
                entityDto.score() != null
                    ? assignmentScoreMapper.toAppDto(entityDto.score())
                    : null)
            .status(assignmentStatusMapper.toAppDto(entityDto.status()))
            .lastActiveAt(entityDto.lastActiveAt())
            .createdAt(entityDto.createdAt());
    for (AssignmentListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case SPACE_ID ->
                assignmentDto.spaceId(Objects.requireNonNull(entityDto.spaceId()).toString());
            case SPACE_NAME ->
                assignmentDto.spaceName(Objects.requireNonNull(entityDto.spaceName()).getText());
            case TEAM ->
                assignmentDto.team(
                    teamMapper.toSummaryAppDto(Objects.requireNonNull(entityDto.team())));
            case ADVISORS ->
                assignmentDto.advisors(
                    spaceMemberMapper.toSummaryAppPageDto(
                        Objects.requireNonNull(entityDto.advisors())));
            case TASK ->
                assignmentDto.task(
                    taskMapper.toSummaryAppDto(Objects.requireNonNull(entityDto.task())));
            case LABELS ->
                assignmentDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(entityDto.labels())));
          };
    }
    return assignmentDto.build();
  }

  /**
   * Map the provided {@code assignment} to an {@code AssignmentDto.Builder} with non-optional
   * fields set.
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull Assignment assignment) {
    return AssignmentDto.newBuilder()
        .id(assignment.getAssignmentId().toString())
        .progress(assignment.getProgress().getPercentage())
        .endedAt(assignment.getEndedAt())
        .score(
            assignment.getScore() != null
                ? assignmentScoreMapper.toAppDto(assignment.getScore())
                : null)
        .status(assignmentStatusMapper.toAppDto(assignment.getStatus()))
        .lastActiveAt(assignment.getLastActiveAt())
        .createdAt(assignment.getCreatedAt());
  }
}
