/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskSummaryDto;
import org.codeberg.lorenzosm.core.application.services.task.internal.TaskEntityDto;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class TaskMapper extends AbstractMapperImpl<TaskEntityDto, TaskSummaryDto> {

  private final SpaceMapper spaceMapper;
  private final SpaceMemberMapper spaceMemberMapper;
  private final LabelMapper labelMapper;
  private final AssignmentMapper assignmentMapper;

  @Inject
  public TaskMapper(
      @Nonnull CursorMapper<Task, TaskCursor> cursorMapper,
      @Nonnull SpaceMapper spaceMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull LabelMapper labelMapper,
      @Nonnull AssignmentMapper assignmentMapper) {
    super(cursorMapper);
    this.spaceMapper = spaceMapper;
    this.spaceMemberMapper = spaceMemberMapper;
    this.labelMapper = labelMapper;
    this.assignmentMapper = assignmentMapper;
  }

  public @Nonnull TaskDto toAppDto(
      @Nonnull Task task,
      @Nonnull SpaceMember taskCreator,
      @Nonnull User taskCreatorUser,
      @Nonnull Space space,
      @Nonnull Set<Label> taskLabels,
      @Nullable AssignmentSummaryDto assignmentSummaryDto,
      boolean userCanRequest) {
    final var tasks =
        TaskDto.newBuilder()
            .id(task.getTaskId().asString())
            .spaceId(space.getSpaceId().asString())
            .spaceName(spaceMapper.toAppDto(space.getName()))
            .title(task.getTitle().getText())
            .statement(task.getStatement().getText())
            .drafted(task.isDrafted())
            .createdAt(task.getCreatedAt())
            .modifiedAt(task.getModifiedAt())
            .creator(spaceMemberMapper.toAppDto(taskCreator, taskCreatorUser, space.getSpaceId()))
            .assignment(assignmentSummaryDto)
            .userCanRequest(userCanRequest);

    // map labels
    final Set<LabelSummaryDto> labelSummaryDtos = new HashSet<>();
    for (Label label : taskLabels) {
      labelSummaryDtos.add(labelMapper.toSummaryAppDto(label));
    }
    tasks.labels(labelSummaryDtos);

    return tasks.build();
  }

  @Override
  public @Nonnull TaskSummaryDto toListableAppDto(@Nonnull TaskEntityDto taskEntityDto) {
    final var taskSummaryDto =
        TaskSummaryDto.newBuilder()
            .id(taskEntityDto.taskId().asString())
            .title(taskEntityDto.title().getText())
            .statementSummary(taskEntityDto.statementSummary())
            .drafted(taskEntityDto.drafted())
            .createdAt(taskEntityDto.createdAt())
            .spaceId(taskEntityDto.spaceId().asString())
            .spaceName(spaceMapper.toAppDto(taskEntityDto.spaceName()));

    if (taskEntityDto.assignment() != null) {
      final AssignmentSummaryDto assignmentSummaryDto =
          assignmentMapper.toSummaryAppDto(taskEntityDto.assignment());
      taskSummaryDto.assignment(assignmentSummaryDto);
    }
    final Set<LabelSummaryDto> labels =
        taskEntityDto.labels().stream()
            .map(labelMapper::toListableAppDto)
            .collect(Collectors.toSet());
    taskSummaryDto.labels(labels);

    return taskSummaryDto.build();
  }
}
