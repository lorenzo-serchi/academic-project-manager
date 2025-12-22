/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEvent;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.update.Update;
import org.codeberg.lorenzosm.core.domain.model.update.Update.TargetType;

@Entity
public class Request extends AggregateRoot<RequestId, RequestEvent> {

  public static final int MAX_REASON_OF_DENIAL_LENGTH = 100;

  @Embedded
  private @NotNull RequestId requestId;

  @Enumerated(EnumType.STRING)
  private @NotNull RequestType type;

  @Enumerated(EnumType.STRING)
  private @NotNull RequestStatus status;

  private @NotBlank String message;

  @NotBlank
  @Size(max = MAX_REASON_OF_DENIAL_LENGTH)
  private String reasonOfDenial;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember requester;

  @ManyToOne(fetch = FetchType.LAZY)
  private SpaceMember reviewer;

  private @NotNull Update.TargetType targetType;

  private @NotBlank String targetId;

  @ElementCollection
  @MapKeyEnumerated(EnumType.STRING)
  @MapKeyColumn(name = "requirement_type")
  @Column(name = "required")
  private @NotNull Map<RequestRequirement, Boolean> requirements;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @PastOrPresent
  private Instant reviewedAt;

  protected Request() {}

  private Request(Builder builder) {
    requestId = Objects.requireNonNull(builder.requestId);
    type = Objects.requireNonNull(builder.type);
    status = Objects.requireNonNull(builder.status);
    message = Objects.requireNonNull(builder.message);
    reasonOfDenial = builder.reasonOfDenial;
    requester = Objects.requireNonNull(builder.requester);
    reviewer = builder.reviewer;
    targetType = Objects.requireNonNull(builder.targetType);
    targetId = Objects.requireNonNull(builder.targetId);
    requirements = Map.copyOf(builder.requirements);
    createdAt = Objects.requireNonNull(builder.createdAt);
    reviewedAt = builder.reviewedAt;
  }

  public static Builder newBuilder(
      @Nonnull RequestId requestId,
      @Nonnull RequestType type,
      @Nonnull String message,
      @Nonnull SpaceMember requester,
      @Nonnull TargetType targetType,
      @Nonnull String targetId) {
    return new Builder(requestId, type, message, requester, targetType, targetId);
  }

  public void accept(@Nonnull SpaceMember reviewer) {
    if (isPending()) {
      this.reviewer = reviewer;
      this.reviewedAt = Instant.now();
      this.status = RequestStatus.ACCEPTED;
    }
  }

  public void deny(@Nonnull SpaceMember reviewer, @Nonnull String reasonOfDenial) {
    if (isPending()) {
      this.reviewer = reviewer;
      this.reviewedAt = Instant.now();
      this.status = RequestStatus.DENIED;
      this.reasonOfDenial = reasonOfDenial;
    }
  }

  public final boolean isPending() {
    return status == RequestStatus.PENDING;
  }

  public @Nonnull RequestType getType() {
    return type;
  }

  public @Nonnull RequestStatus getStatus() {
    return status;
  }

  public @Nonnull RequestId getRequestId() {
    return requestId;
  }

  public @Nonnull String getMessage() {
    return message;
  }

  public @Nullable String getReasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull SpaceMember getRequester() {
    return requester;
  }

  public @Nullable SpaceMember getReviewer() {
    return reviewer;
  }

  public @Nonnull TargetType getTargetType() {
    return targetType;
  }

  public @Nonnull String getTargetId() {
    return targetId;
  }

  public @Nonnull Map<RequestRequirement, Boolean> getRequirements() {
    return requirements;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Instant getReviewedAt() {
    return reviewedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Request request)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(requestId, request.requestId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), requestId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Request.class.getSimpleName() + "[", "]")
        .add("requestId=" + requestId)
        .toString();
  }

  public static final class Builder {

    private final RequestId requestId;
    private final RequestType type;
    private final RequestStatus status;
    private final String message;
    private final SpaceMember requester;
    private final TargetType targetType;
    private final String targetId;
    private final Instant createdAt;

    private String reasonOfDenial = null;
    private SpaceMember reviewer = null;
    private Map<RequestRequirement, Boolean> requirements = new EnumMap<>(RequestRequirement.class);
    private Instant reviewedAt = null;

    private Builder(
        @Nonnull RequestId requestId,
        @Nonnull RequestType type,
        @Nonnull String message,
        @Nonnull SpaceMember requester,
        @Nonnull TargetType targetType,
        @Nonnull String targetId) {
      this.requestId = requestId;
      this.type = type;
      this.status = RequestStatus.PENDING;
      this.message = message;
      this.requester = requester;
      this.targetType = targetType;
      this.targetId = targetId;
      this.createdAt = Instant.now();
    }

    public Builder requirement(@NotNull RequestRequirement requirement) {
      this.requirements.put(requirement, true);
      return this;
    }

    public Request build() {
      return new Request(this);
    }
  }
}
