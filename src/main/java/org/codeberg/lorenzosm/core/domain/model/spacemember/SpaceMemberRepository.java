/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public interface SpaceMemberRepository extends BaseRepository<SpaceMember> {

  Optional<SpaceMember> findById(
      @Nonnull SpaceMemberId id, @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy);

  /**
   * Finds all space members in the given space from the given user ids.
   *
   * @throws SpaceMemberNotFoundException if any of the users is not found in the space.
   */
  @Nonnull
  Set<SpaceMember> findByUserIdsInSpaceOfTask(
      @Nonnull Set<UserId> userIds,
      @Nonnull TaskId taskId,
      @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy);

  /** Finds all advisors part of the given assignment. */
  @Nonnull
  Set<SpaceMember> findAdvisorsOfAssignment(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy);

  /** Finds the member of the given space having the given user id. */
  Optional<SpaceMember> findByUserIdInSpace(
      @Nonnull UserId userId,
      @Nonnull SpaceId spaceId,
      @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy);

  Optional<SpaceMember> findOrganizerForSpace(
      @Nonnull SpaceId spaceId, @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy);

  boolean isMemberOfSpace(@Nonnull UserId userId, @Nonnull SpaceId spaceId);

  long countSpaceMembers(@Nonnull SpaceId spaceId);
}
