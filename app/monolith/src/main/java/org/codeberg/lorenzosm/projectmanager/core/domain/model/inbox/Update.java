/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
public class Update extends AbstractBaseEntity {

  @Embedded private @NotNull UpdateIdExt updateId;

  @Enumerated(EnumType.STRING)
  private @NotNull UpdateType type;

  @Column(columnDefinition = "jsonb")
  @JdbcTypeCode(SqlTypes.JSON)
  private @NotBlank String payload;

  private @NotNull @PastOrPresent Instant createdAt;

  protected Update() {}

  private Update(
      @Nonnull UpdateIdExt updateId,
      @Nonnull UpdateType type,
      @Nonnull String payload,
      @Nonnull Instant now) {
    this.updateId = Objects.requireNonNull(updateId);
    this.type = Objects.requireNonNull(type);
    this.payload = Objects.requireNonNull(payload);
    this.createdAt = Objects.requireNonNull(now);
  }

  public static @Nonnull Update of(
      @Nonnull UpdateIdExt updateId,
      @Nonnull UpdateType type,
      @Nonnull String payload,
      @Nonnull Instant now) {
    return new Update(updateId, type, payload, now);
  }

  public @Nonnull UpdateIdExt getUpdateId() {
    return updateId;
  }

  public @Nonnull UpdateType getType() {
    return type;
  }

  public @Nonnull String getPayload() {
    return payload;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), updateId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Update update)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(updateId, update.updateId);
  }

  public enum UpdateType {
    ANNOUNCEMENT_CREATED,
    ASSIGNMENT_CREATED,
    ASSIGNMENT_MILESTONE_CREATED,
    ASSIGNMENT_PROGRESS_REVIEWED,
    ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
    REQUEST_ACCEPTED,
    REQUEST_CANCELLED,
    REQUEST_DENIED,
    RESOURCE_CREATED,
    STUDENT_JOINED_SPACE,
    SUCCESSFULLY_JOINED_TEAM,
    TASK_ASSIGNMENT_REQUESTED,
    TEAM_JOIN_REQUESTED,
    TEAM_VERIFICATION_REQUESTED,
    TEAM_VERIFIED,
    TOPIC_CREATED
  }
}
