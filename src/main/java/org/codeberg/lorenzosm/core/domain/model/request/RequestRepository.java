/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public interface RequestRepository extends BaseRepository<Request> {

  <T extends Request> Optional<T> findById(
      @Nonnull Class<T> requestClazz,
      @Nonnull RequestId requestId,
      @Nonnull EntityLoadStrategy<T> loadStrategy);

  boolean isPendingTeamVerificationRequest(@Nonnull TeamId teamId);

  boolean isPendingTaskAssignmentRequest(@Nonnull TeamId teamId);

  boolean isPendingTeamJoinRequest(@Nonnull TeamId teamId, @Nonnull SpaceMemberId requesterId);

  boolean isPendingAssignmentProgressReviewRequest(@Nonnull AssignmentId assignmentId);
}
