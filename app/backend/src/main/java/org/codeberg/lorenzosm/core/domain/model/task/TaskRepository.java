/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public interface TaskRepository extends BaseRepository<Task> {

  boolean isTaskCreatorLeaderOfTeam(@Nonnull TaskId taskId, @Nonnull TeamId teamId);

  Optional<Task> findById(@Nonnull TaskId taskId, @Nonnull EntityLoadStrategy<Task> loadStrategy);

  Optional<Task> findByAssignment(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<Task> loadStrategy);

  boolean existsByTitle(@Nonnull TaskTitle title);
}
