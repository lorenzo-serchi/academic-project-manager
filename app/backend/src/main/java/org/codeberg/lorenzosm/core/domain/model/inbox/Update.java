/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// FIXME [performance] most of the Update data is needlessly duplicated for the sole purpose of
//  having a 'seenAt' field per-user. This is especially problematic if the update is delivered to
//  many users at once (e.g., space-wide updates such as announcements). Use a separate mapper
//  instead.

@Entity
public class Update extends AggregateRoot<UpdateId, DomainEvent<UpdateId>> {

  @Embedded
  private @NotNull UpdateId updateId;

  @Enumerated(EnumType.STRING)
  private @NotNull UpdateType type;

  @Column(columnDefinition = "jsonb")
  @JdbcTypeCode(SqlTypes.JSON)
  private @NotBlank String payload;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Inbox inbox;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserId userId;

  @PastOrPresent
  private Instant seenAt;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  protected Update() {}

  Update(
      @Nonnull UpdateId updateId,
      @Nonnull UpdateType type,
      @Nonnull String payload,
      @Nonnull Inbox inbox,
      @Nonnull Instant createdAt) {
    this.updateId = Objects.requireNonNull(updateId);
    this.type = Objects.requireNonNull(type);
    this.payload = Objects.requireNonNull(payload);
    this.inbox = Objects.requireNonNull(inbox);
    this.userId = inbox.getUserId();
    this.createdAt = Objects.requireNonNull(createdAt);
  }

  public void markAsSeen() {
    if (seenAt == null) {
      seenAt = Instant.now();
    }
  }

  public boolean isSeen(){
    return seenAt != null;
  }

  public @Nonnull UpdateId getUpdateId() {
    return updateId;
  }

  public @Nonnull UpdateType getType() {
    return type;
  }

  public @Nonnull String getPayload() {
    return payload;
  }

  public @Nonnull Inbox getInbox() {
    return inbox;
  }

  public @Nonnull UserId getUserId() {
    return userId;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Update update)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(updateId, update.updateId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), updateId);
  }

  public enum UpdateType {
    TEAM_VERIFICATION_REQUESTED,
    TASK_ASSIGNMENT_REQUESTED,
    ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
    TEAM_JOIN_REQUESTED,
    REQUEST_DENIED,
    REQUEST_ACCEPTED,
    REQUEST_CANCELLED,
    TEAM_VERIFIED,
    ASSIGNMENT_CREATED,
    ASSIGNMENT_PROGRESS_REVIEWED,
    STUDENT_JOINED_SPACE,
    ASSIGNMENT_MILESTONE_CREATED,
    TOPIC_CREATED,
    RESOURCE_CREATED
  }
}
