/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;

public abstract sealed class RequestEntityDto implements EntityDto
    permits AssignmentProgressReviewRequestEntityDto,
        TaskAssignmentRequestEntityDto,
        TeamJoinRequestEntityDto,
        TeamVerificationRequestEntityDto {

  private final Long id;
  private final RequestIdExt requestId;
  private final SpaceIdExt spaceId;
  private final SpaceName spaceName;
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
    spaceName = builder.spaceName;
    status = builder.status;
    message = builder.message;
    reasonOfDenial = builder.reasonOfDenial;
    requester = builder.requester;
    reviewer = builder.reviewer;
    createdAt = builder.createdAt;
    reviewedAt = builder.reviewedAt;
  }

  public long id() {
    return id;
  }

  public @Nonnull RequestIdExt requestId() {
    return requestId;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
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

    private long id;
    private RequestIdExt requestId;
    private SpaceIdExt spaceId;
    private SpaceName spaceName;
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

    public B id(long id) {
      this.id = id;
      return self();
    }

    public B requestId(@Nonnull RequestIdExt requestId) {
      this.requestId = requestId;
      return self();
    }

    public B spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return self();
    }

    public B spaceName(@Nonnull SpaceName spaceName) {
      this.spaceName = spaceName;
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
