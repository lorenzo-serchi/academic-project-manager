/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class AssignmentProgressReviewRequested extends RequestEvent {

  private final AssignmentIdExt assignmentId;
  private final SpaceIdExt spaceId;
  private final SpaceName spaceName;
  private final RequestMessage message;

  AssignmentProgressReviewRequested(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestIdExt aggregateId,
      @Nonnull SpaceIdExt spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserIdExt requesterUserId,
      @Nonnull AssignmentIdExt assignmentId) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.assignmentId = assignmentId;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.message = message;
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull RequestMessage message() {
    return message;
  }
}
