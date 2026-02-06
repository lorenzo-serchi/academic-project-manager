/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public interface AssignmentRepository extends BaseRepository<Assignment> {

  Optional<Assignment> findById(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<Assignment> loadStrategy);

  boolean isAssignedCandidate(@Nonnull AssignmentId assignmentId, @Nonnull UserId userId);

  boolean isAssignedAdvisor(@Nonnull AssignmentId assignmentId, @Nonnull UserId userId);
}
