/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomAfterOrAt;
import static org.codeberg.lorenzosm.testsupport.testdata.models.TaskModels.CREATE_TASK_COMMAND_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.TaskModels.TASK_MODEL;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.core.application.dto.task.in.AssignTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.instancio.Instancio;

public final class TaskGenerator {

  private TaskGenerator() {}

  public static @Nonnull Task generateTask(
      @Nonnull Space space, @Nonnull SpaceMember creator) {
    final Instant createdAt = randomAfterOrAt(creator.getJoinedAt());
    return Instancio.of(TASK_MODEL)
        .set(field(Task::getSpace), space)
        .set(field(Task::getCreatedAt), createdAt)
        .set(field(Task::getModifiedAt), createdAt)
        .set(field(Task::getCreator), creator)
        .set(field(Task::getCreatorUserId), creator.getUserId())
        .create();
  }

  public static @Nonnull Set<Task> generateTasks(
      @Nonnull Set<Space> spaces, @Nonnull SpaceMember creator, int taskCount) {
    final Set<Task> tasks = new HashSet<>();
    for(Space space : spaces){
      for(int i=0; i<taskCount; i++){
        tasks.add(generateTask(space, creator));
      }
    }
    return tasks;
  }


  /** Returns a command to create a task in the space with the space's organizer as the creator. */
  public static @Nonnull CreateTaskCommand generateCreateTaskCommand(
      @Nonnull Space space, @Nonnull Set<Label> labels) {
    return Instancio.of(CREATE_TASK_COMMAND_MODEL)
        .set(field(CreateTaskCommand::spaceId), space.getSpaceId())
        .set(field(CreateTaskCommand::creatorUserId), space.getOrganizerUserId())
        .set(field(CreateTaskCommand::labelIds),
            labels.stream().map(Label::getLabelId).collect(Collectors.toSet()))
        .create();
  }

  /** Returns a command to assign a task to the given team and advisors. */
  public static @Nonnull AssignTaskCommand generateAssignTaskCommand(
      @Nonnull Task task, @Nonnull Team team, @Nonnull Set<User> advisors) {
    return AssignTaskCommand.newBuilder()
        .taskId(task.getTaskId())
        .teamId(team.getTeamId())
        .advisorUserIds(advisors.stream().map(User::getUserId).collect(Collectors.toSet()))
        .build();
  }
}
