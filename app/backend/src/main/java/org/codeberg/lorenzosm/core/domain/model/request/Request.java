/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import static org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventFactory.requestAccepted;
import static org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventFactory.requestCancelled;
import static org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventFactory.requestDenied;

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
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedSubgraph;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEvent;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@NamedEntityGraph(
    name = Request.PLAN_1,
    attributeNodes = {
      @NamedAttributeNode(value = "requester", subgraph = "requesterUser"),
      @NamedAttributeNode(value = "reviewer", subgraph = "reviewerUser"),
      @NamedAttributeNode(value = "space")
    },
    subgraphs = {
      @NamedSubgraph(name = "requesterUser", attributeNodes = @NamedAttributeNode("user")),
      @NamedSubgraph(name = "reviewerUser", attributeNodes = @NamedAttributeNode("user"))
    })
@NamedEntityGraph(
    name = Request.WITH_REQUESTER,
    attributeNodes = @NamedAttributeNode(value = "requester", subgraph = "requesterUser"))
@NamedEntityGraph(
    name = Request.WITH_SPACE,
    attributeNodes = @NamedAttributeNode(value = "space"))
public abstract class Request extends AggregateRoot<RequestId, RequestEvent> {

  static final String PLAN_1 = "graph.Request.plan1";
  static final String WITH_REQUESTER = "graph.Request.withRequester";
  static final String WITH_SPACE = "graph.Request.withSpace";

  @Embedded
  private @NotNull RequestId requestId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Space space;

  @Enumerated(EnumType.STRING)
  private @NotNull RequestType type;

  @Enumerated(EnumType.STRING)
  private @NotNull RequestStatus status;

  @Embedded
  private @NotNull RequestMessage message;

  @Embedded
  @AttributeOverride(name = RequestMessage_.MESSAGE_TEXT, column = @Column(name = "reasonOfDenial"))
  private RequestMessage reasonOfDenial;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember requester;

  @ManyToOne(fetch = FetchType.LAZY)
  private SpaceMember reviewer;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @PastOrPresent
  private Instant reviewedAt;

  protected Request() {}

  protected Request(
      @Nonnull RequestId requestId,
      @Nonnull RequestType type,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester) {
    this.requestId = Objects.requireNonNull(requestId);
    this.type = Objects.requireNonNull(type);
    this.space = Objects.requireNonNull(space);
    this.status = RequestStatus.PENDING;
    this.message = Objects.requireNonNull(message);
    this.reasonOfDenial = null;
    this.requester = Objects.requireNonNull(requester);
    this.reviewer = null;
    this.createdAt = Instant.now();
    this.reviewedAt = null;
  }

  protected void accept(@Nonnull SpaceMember reviewer) {
    if (isReviewed()) {
      throw RequestException.ofRequestAlreadyReviewed();
    }
    this.reviewer = reviewer;
    this.reviewedAt = Instant.now();
    this.status = RequestStatus.ACCEPTED;
    raiseEvent(requestAccepted(requestId, requester.getUserId()));
  }

  public void deny(@Nonnull SpaceMember reviewer, @Nonnull RequestMessage reasonOfDenial) {
    if (isReviewed()) {
      throw RequestException.ofRequestAlreadyReviewed();
    }
    this.reviewer = reviewer;
    this.reviewedAt = Instant.now();
    this.status = RequestStatus.DENIED;
    this.reasonOfDenial = reasonOfDenial;
    raiseEvent(requestDenied(requestId, requester.getUserId(), reasonOfDenial));
  }

  public void cancel() {
    if (isReviewed()) {
      throw RequestException.ofRequestAlreadyReviewed();
    }
    this.reviewedAt = Instant.now();
    this.status = RequestStatus.CANCELLED;
    raiseEvent(requestCancelled(requestId, requester.getUserId()));
  }

  public @Nonnull RequestType getType() {
    return type;
  }

  public final boolean isReviewed() {
    return reviewedAt != null;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nonnull RequestStatus getStatus() {
    return status;
  }

  public @Nonnull RequestId getRequestId() {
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

  public enum LoadStrategy implements EntityLoadStrategy<Request> {
    /** Load the request alongside the requester (and user), reviewer (and user), and the space. */
    LOAD_PLAN_1(PLAN_1),

    LOAD_WITH_REQUESTER(WITH_REQUESTER),

    LOAD_WITH_SPACE(WITH_SPACE);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {
      this.strategyId = strategyId;
    }

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }
}
