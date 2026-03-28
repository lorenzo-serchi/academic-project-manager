/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public interface TeamRepository extends BaseRepository<Team> {

  Optional<Team> findById(@Nonnull TeamId teamId, @Nonnull EntityLoadStrategy<Team> loadStrategy);

  Optional<Team> findByAssignment(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<Team> loadStrategy);

  boolean isTeamAssigned(@Nonnull TeamId teamId);

  boolean isUserLeaderOfVerifiedAndUnassignedTeam(@Nonnull SpaceId spaceId, @Nonnull UserId userId);
}
