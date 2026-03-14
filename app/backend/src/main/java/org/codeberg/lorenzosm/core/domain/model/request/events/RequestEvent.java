/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public abstract sealed class RequestEvent extends AbstractDomainEvent<RequestId>
    permits AssignmentProgressReviewRequested,
        RequestAccepted,
        RequestCancelled,
        RequestDenied,
        TaskAssignmentRequested,
        TeamJoinRequested,
        TeamVerificationRequested {

  private final UserId requestMessage;

  RequestEvent(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestId aggregateId,
      @Nonnull UserId requesterUserId) {
    super(id, timestamp, aggregateId);
    this.requestMessage = requesterUserId;
  }

  public @Nonnull UserId requesterUserId() {
    return requestMessage;
  }
}
