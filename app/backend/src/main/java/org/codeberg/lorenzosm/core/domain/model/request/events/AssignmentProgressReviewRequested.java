/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class AssignmentProgressReviewRequested extends RequestEvent {

  private final AssignmentId assignmentId;
  private final SpaceId spaceId;
  private final SpaceName spaceName;
  private final RequestMessage message;

  AssignmentProgressReviewRequested(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestId aggregateId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull AssignmentId assignmentId) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.assignmentId = assignmentId;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.message = message;
  }

  public @Nonnull AssignmentId assignmentId() {
    return assignmentId;
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull RequestMessage message() {
    return message;
  }
}
