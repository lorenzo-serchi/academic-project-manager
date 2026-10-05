/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.request;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events.RequestEventFactory.requestAccepted;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events.RequestEventFactory.requestCancelled;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events.RequestEventFactory.requestDenied;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestException.RequestError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events.RequestEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class Request extends AggregateRoot<RequestIdExt, RequestEvent> {

  // Domain Assertions
  public static final DomainAssertion<Request> accepting =
      (request, runner) ->
          RequestStatus.transitioning.runWith(request.status, RequestStatus.ACCEPTED, runner);

  public static final DomainAssertion<Request> denying =
      (request, runner) ->
          RequestStatus.transitioning.runWith(request.status, RequestStatus.DENIED, runner);

  public static final DomainAssertion<Request> canceling =
      (request, runner) ->
          RequestStatus.transitioning.runWith(request.status, RequestStatus.CANCELED, runner);

  @Embedded private @NotNull RequestIdExt requestId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Space space;

  @Enumerated(EnumType.STRING)
  private @NotNull RequestType type;

  @Enumerated(EnumType.STRING)
  private @NotNull RequestStatus status;

  @Embedded private @NotNull RequestMessage message;

  @Embedded
  @AttributeOverride(name = RequestMessage_.MESSAGE_TEXT, column = @Column(name = "reasonOfDenial"))
  private RequestMessage reasonOfDenial;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember requester;

  @ManyToOne(fetch = FetchType.LAZY)
  private SpaceMember reviewer;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant reviewedAt;

  // TODO [deletion] add tombstonedAt

  protected Request() {}

  protected Request(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestType type,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    this.requestId = Objects.requireNonNull(requestId);
    this.type = Objects.requireNonNull(type);
    this.space = Objects.requireNonNull(space);
    this.status = RequestStatus.PENDING;
    this.message = Objects.requireNonNull(message);
    this.reasonOfDenial = null;
    this.requester = Objects.requireNonNull(requester);
    this.reviewer = null;
    this.createdAt = now;
    this.reviewedAt = null;
  }

  /** <strong>Performance note</strong>: {@code requester} is expected to be loaded. */
  protected void accept(@Nonnull SpaceMember reviewer, @Nonnull Instant now) {
    if (accepting.isGrantedFor(this, notThrowingOn(RequestError.ALREADY_ACCEPTED))) {
      this.reviewer = reviewer;
      this.reviewedAt = now;
      this.status = RequestStatus.ACCEPTED;
      raiseEvent(requestAccepted(this, now));
    }
  }

  /** <strong>Performance note</strong>: {@code requester} is expected to be loaded. */
  public void deny(
      @Nonnull SpaceMember reviewer,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull Instant now) {
    if (denying.isGrantedFor(this, notThrowingOn(RequestError.ALREADY_DENIED))) {
      this.reviewer = reviewer;
      this.reviewedAt = now;
      this.status = RequestStatus.DENIED;
      this.reasonOfDenial = reasonOfDenial;
      raiseEvent(requestDenied(this, now));
    }
  }

  /** <strong>Performance note</strong>: {@code requester} is expected to be loaded. */
  public void cancel(@Nonnull Instant now) {
    if (canceling.isGrantedFor(this, notThrowingOn(RequestError.ALREADY_CANCELED))) {
      this.reviewedAt = now;
      this.status = RequestStatus.CANCELED;
      raiseEvent(requestCancelled(this, now));
    }
  }

  public @Nonnull RequestType getType() {
    return type;
  }

  public boolean isReviewed() {
    return status.isReviewed();
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nonnull RequestStatus getStatus() {
    return status;
  }

  public @Nonnull RequestIdExt getRequestId() {
    return requestId;
  }

  public @Nonnull RequestMessage getMessage() {
    return message;
  }

  public @Nullable RequestMessage getReasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull SpaceMember getRequester() {
    return requester;
  }

  public @Nullable SpaceMember getReviewer() {
    return reviewer;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Instant getReviewedAt() {
    return reviewedAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), requestId);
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
  public String toString() {
    return new StringJoiner(", ", Request.class.getSimpleName() + "[", "]")
        .add("requestId=" + requestId)
        .toString();
  }

  public enum RequestLoadableField implements EntityLoadableField {
    REQUESTER,
    REQUESTER_USER,
    REVIEWER,
    REVIEWER_USER,
    SPACE
  }
}
