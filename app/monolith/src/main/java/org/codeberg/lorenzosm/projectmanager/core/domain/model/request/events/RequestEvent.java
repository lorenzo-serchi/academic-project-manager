/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public abstract sealed class RequestEvent extends AbstractDomainEvent<RequestIdExt>
    permits AssignmentProgressReviewRequested,
        RequestReviewed,
        TaskAssignmentRequested,
        TeamJoinRequested,
        TeamVerificationRequested {

  private final UserIdExt requestMessage;

  RequestEvent(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestIdExt aggregateId,
      @Nonnull UserIdExt requesterUserId) {
    super(id, timestamp, aggregateId);
    this.requestMessage = requesterUserId;
  }

  public @Nonnull UserIdExt requesterUserId() {
    return requestMessage;
  }
}
