/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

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
