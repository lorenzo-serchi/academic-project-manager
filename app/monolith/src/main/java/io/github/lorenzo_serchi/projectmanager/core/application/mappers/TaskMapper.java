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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TaskEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;

@ApplicationScoped
public class TaskMapper {

  private final TaskStatusMapper taskStatusMapper;
  private final SpaceMemberMapper spaceMemberMapper;
  private final LabelMapper labelMapper;
  private final AssignmentMapper assignmentMapper;
  private final PageMapper pageMapper;

  @Inject
  public TaskMapper(
      @Nonnull TaskStatusMapper taskStatusMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull LabelMapper labelMapper,
      @Nonnull AssignmentMapper assignmentMapper,
      @Nonnull PageMapper pageMapper) {
    this.taskStatusMapper = taskStatusMapper;
    this.spaceMemberMapper = spaceMemberMapper;
    this.labelMapper = labelMapper;
    this.assignmentMapper = assignmentMapper;
    this.pageMapper = pageMapper;
  }

  /** Map the provided {@code task} to a {@code TaskDto} with non-optional fields set. */
  public @Nonnull TaskDto toSummaryAppDto(@Nonnull Task task) {
    return toAppDtoBuilder(task).build();
  }

  /**
   * Map the provided {@code task} to a {@code TaskDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the task is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and {@code user}) if {@link TaskFetchOptionalField#CREATOR CREATOR} is
   *       in {@code fieldsToInclude}.
   *   <li>{@code assignment} if {@link TaskFetchOptionalField#ASSIGNMENT ASSIGNMENT} is in {@code
   *       fieldsToInclude}.
   *   <li>{@code space} if {@link TaskFetchOptionalField#SPACE_ID SPACE_ID} or {@link
   *       TaskFetchOptionalField#SPACE_NAME SPACE_NAME} is in {@code fieldsToInclude}.
   * </ul>
   *
   * @throws NullPointerException if:
   *     <ul>
   *       <li>{@code taskLabels} is {@code null} and {@link TaskFetchOptionalField#LABELS LABELS}
   *           is in {@code fieldsToInclude}
   *       <li>{@code domainCapabilities} is {@code null} and {@link
   *           TaskFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   */
  public @Nonnull TaskDto toAppDto(
      @Nonnull Task task,
      @Nullable CursoredPage<LabelEntityDto> taskLabels,
      @Nullable TaskCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<TaskFetchOptionalField> fieldsToInclude) {
    final var taskDto = toAppDtoBuilder(task);
    for (TaskFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CREATOR ->
                taskDto.creator(
                    spaceMemberMapper.toAppDto(
                        task.getCreator(), null, Set.of(SpaceMemberFetchOptionalField.USER)));
            case ASSIGNMENT ->
                taskDto.assignment(
                    task.getAssignment() != null
                        ? assignmentMapper.toSummaryAppDto(task.getAssignment())
                        : null);
            case SPACE_ID -> taskDto.spaceId(task.getSpace().getSpaceId().toString());
            case SPACE_NAME -> taskDto.spaceId(task.getSpace().getName().getText());
            case LABELS ->
                taskDto.labels(labelMapper.toSummaryAppPageDto(Objects.requireNonNull(taskLabels)));
            case CAPABILITIES ->
                taskDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return taskDto.build();
  }

  public @Nonnull TaskDto toSummaryAppDto(@Nonnull TaskEntityDto entityDto) {
    return doToAppDto(entityDto, emptySet());
  }

  public @Nonnull CursoredPageDto<TaskDto> toAppPageDto(
      @Nonnull CursoredPage<TaskEntityDto> entityDtos,
      @Nonnull Set<TaskListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  private @Nonnull TaskDto doToAppDto(
      @Nonnull TaskEntityDto entityDto, @Nonnull Set<TaskListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var taskDto =
        TaskDto.newBuilder()
            .id(entityDto.taskId().toString())
            .title(entityDto.title().getText())
            .statement(entityDto.statementSummary())
            .status(taskStatusMapper.toAppDto(entityDto.taskStatus()))
            .createdAt(entityDto.createdAt())
            .modifiedAt(entityDto.modifiedAt())
            .pendingRequestsCount(entityDto.pendingRequestsCount());
    for (TaskListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CREATOR ->
                taskDto.creator(
                    spaceMemberMapper.toAppDto(
                        Objects.requireNonNull(entityDto.creator()),
                        Set.of(SpaceMemberListOptionalField.USER)));
            case ASSIGNMENT ->
                taskDto.assignment(
                    entityDto.assignment() != null
                        ? assignmentMapper.toSummaryAppDto(entityDto.assignment())
                        : null);
            case SPACE_ID ->
                taskDto.spaceId(Objects.requireNonNull(entityDto.spaceId()).toString());
            case SPACE_NAME ->
                taskDto.spaceName(Objects.requireNonNull(entityDto.spaceName()).getText());
            case LABELS ->
                taskDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(entityDto.labels())));
          };
    }
    return taskDto.build();
  }

  private @Nonnull Builder toAppDtoBuilder(@Nonnull Task task) {
    return TaskDto.newBuilder()
        .id(task.getTaskId().toString())
        .title(task.getTitle().getText())
        .statement(task.getStatement().getText())
        .status(taskStatusMapper.toAppDto(task.getStatus()))
        .createdAt(task.getCreatedAt())
        .modifiedAt(task.getModifiedAt())
        .pendingRequestsCount(task.getPendingRequestsCount());
  }
}
