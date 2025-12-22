/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.ModelFactory;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.team.Team;

public final class TaskFactory extends ModelFactory {

  private TaskFactory() {}

  static Assignment initializeAssignment(
      @Nonnull Task task, @Nonnull Team team, @Nonnull Set<SpaceMember> advisors) {
    return new Assignment(AssignmentId.of(randomId()), task, team, advisors);
  }

  public static Task.Builder initializeTask(
      @Nonnull Space space,
      @Nonnull TaskTitle title,
      @Nonnull TaskStatement statement,
      @Nonnull SpaceMember creator) {
    return Task.newBuilder(TaskId.of(randomId()), space, title, statement, creator);
  }
}
