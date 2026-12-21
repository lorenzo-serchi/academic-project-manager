/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public abstract sealed class RequestReviewCmd
    permits ReviewAssignmentProgressRequestReviewCmd,
        TeamJoinRequestReviewCmd,
        TaskAssignmentRequestReviewCmd,
        TeamVerificationRequestReviewCmd {

  private final RequestIdExt requestId;
  private final boolean accepted;
  private final RequestMessage reasonOfDenial;
  private final UserIdExt reviewerUserId;

  protected <B extends Builder<B>> RequestReviewCmd(@Nonnull Builder<B> builder) {
    requestId = Objects.requireNonNull(builder.requestId);
    accepted = builder.accepted;
    reasonOfDenial = builder.reasonOfDenial;
    reviewerUserId = Objects.requireNonNull(builder.reviewerUserId);
  }

  public @Nonnull RequestIdExt requestId() {
    return requestId;
  }

  public boolean accepted() {
    return accepted;
  }

  public @Nullable RequestMessage reasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull UserIdExt reviewerUserId() {
    return reviewerUserId;
  }

  public abstract static class Builder<B extends Builder<B>> {

    private RequestIdExt requestId;
    private boolean accepted;
    private RequestMessage reasonOfDenial;
    private UserIdExt reviewerUserId;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B requestId(@Nonnull RequestIdExt requestId) {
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

    public B reviewerUserId(@Nonnull UserIdExt reviewerUserId) {
      this.reviewerUserId = reviewerUserId;
      return self();
    }

    public abstract @Nonnull RequestReviewCmd build();
  }
}
