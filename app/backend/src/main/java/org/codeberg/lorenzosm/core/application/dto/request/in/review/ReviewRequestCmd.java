/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.review;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public abstract sealed class ReviewRequestCmd
    permits ReviewAssignmentProgressReviewRequestCmd,
        ReviewTeamJoinRequestCmd,
        ReviewTaskAssignmentRequestCmd,
        ReviewTeamVerificationRequestCmd {

  private final RequestId requestId;
  private final boolean accepted;
  private final RequestMessage reasonOfDenial;
  private final UserId reviewerUserId;

  protected <B extends Builder<B>> ReviewRequestCmd(@Nonnull Builder<B> builder) {
    requestId = Objects.requireNonNull(builder.requestId);
    accepted = builder.accepted;
    reasonOfDenial = builder.reasonOfDenial;
    reviewerUserId = Objects.requireNonNull(builder.reviewerUserId);
  }

  public @Nonnull RequestId requestId() {
    return requestId;
  }

  public boolean accepted() {
    return accepted;
  }

  public @Nullable RequestMessage reasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull UserId reviewerUserId() {
    return reviewerUserId;
  }

  public abstract static class Builder<B extends Builder<B>> {

    private RequestId requestId;
    private boolean accepted;
    private RequestMessage reasonOfDenial;
    private UserId reviewerUserId;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B requestId(@Nonnull RequestId requestId) {
      this.requestId = requestId;
      return self();
    }

    public B accepted(boolean accepted) {
      this.accepted = accepted;
      return self();
    }

    public B reasonOfDenial(@Nonnull RequestMessage reasonOfDenial) {
      this.reasonOfDenial = reasonOfDenial;
      return self();
    }

    public B reviewerUserId(@Nonnull UserId reviewerUserId) {
      this.reviewerUserId = reviewerUserId;
      return self();
    }

    public abstract @Nonnull ReviewRequestCmd build();
  }
}
