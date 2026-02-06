/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.request.RequestStatus;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public abstract sealed class RequestEntityDto implements EntityDto
    permits AssignmentProgressReviewRequestEntityDto,
        TaskAssignmentRequestEntityDto,
        TeamJoinRequestEntityDto,
        TeamVerificationRequestEntityDto {

  private final Long id;
  private final RequestId requestId;
  private final SpaceId spaceId;
  private final RequestStatus status;
  private final RequestMessage message;
  private final RequestMessage reasonOfDenial;
  private final UserEntityDto requester;
  private final UserEntityDto reviewer;
  private final Instant createdAt;
  private final Instant reviewedAt;

  protected <B extends Builder<B>> RequestEntityDto(@Nonnull Builder<B> builder) {
    id = builder.id;
    requestId = builder.requestId;
    spaceId = builder.spaceId;
    status = builder.status;
    message = builder.message;
    reasonOfDenial = builder.reasonOfDenial;
    requester = builder.requester;
    reviewer = builder.reviewer;
    createdAt = builder.createdAt;
    reviewedAt = builder.reviewedAt;
  }

  public @Nullable Long id() {
    return id;
  }

  public @Nonnull RequestId requestId() {
    return requestId;
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nonnull RequestStatus status() {
    return status;
  }

  public @Nonnull RequestMessage message() {
    return message;
  }

  public @Nullable RequestMessage reasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull UserEntityDto requester() {
    return requester;
  }

  public @Nullable UserEntityDto reviewer() {
    return reviewer;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable Instant reviewedAt() {
    return reviewedAt;
  }

  public abstract static class Builder<B extends Builder<B>> {

    private Long id;
    private RequestId requestId;
    private SpaceId spaceId;
    private RequestStatus status;
    private RequestMessage message;
    private RequestMessage reasonOfDenial;
    private UserEntityDto requester;
    private UserEntityDto reviewer;
    private Instant createdAt;
    private Instant reviewedAt;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B id(@Nullable Long id) {
      this.id = id;
      return self();
    }

    public B requestId(@Nonnull RequestId requestId) {
      this.requestId = requestId;
      return self();
    }

    public B spaceId(@Nonnull SpaceId spaceId) {
      this.spaceId = spaceId;
      return self();
    }

    public B status(@Nonnull RequestStatus status) {
      this.status = status;
      return self();
    }

    public B message(@Nonnull RequestMessage message) {
      this.message = message;
      return self();
    }

    public B reasonOfDenial(@Nullable RequestMessage reasonOfDenial) {
      this.reasonOfDenial = reasonOfDenial;
      return self();
    }

    public B requester(@Nonnull UserEntityDto requester) {
      this.requester = requester;
      return self();
    }

    public B reviewer(@Nullable UserEntityDto reviewer) {
      this.reviewer = reviewer;
      return self();
    }

    public B createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return self();
    }

    public B reviewedAt(@Nullable Instant reviewedAt) {
      this.reviewedAt = reviewedAt;
      return self();
    }

    public abstract @Nonnull RequestEntityDto build();
  }
}
