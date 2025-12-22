/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.update;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Embeddable
public class Update {

  private @NotBlank String message;

  @Enumerated(EnumType.STRING)
  private @NotNull UpdateType type;

  @Enumerated(EnumType.STRING)
  private @NotNull TargetType targetType;

  private @NotBlank String targetId;

  @JdbcTypeCode(SqlTypes.JSON)
  private @NotBlank String payloadJson;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  protected Update() {}

  public Update(
      @Nonnull String message,
      @Nonnull UpdateType type,
      @Nonnull TargetType targetType,
      @Nonnull String targetId,
      @Nonnull String payloadJson) {
    this.message = Objects.requireNonNull(message);
    this.type = Objects.requireNonNull(type);
    this.targetType = Objects.requireNonNull(targetType);
    this.targetId = Objects.requireNonNull(targetId);
    this.payloadJson = Objects.requireNonNull(payloadJson);
    this.createdAt = Instant.now();
  }

  public @Nonnull String getMessage() {
    return message;
  }

  public @Nonnull UpdateType getType() {
    return type;
  }

  public @Nonnull TargetType getTargetType() {
    return targetType;
  }

  public @Nonnull String getTargetId() {
    return targetId;
  }

  public @Nonnull String getPayloadJson() {
    return payloadJson;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public enum UpdateType {
    TEAM_VERIFICATION_REQUESTED,
    TEAM_VERIFIED,
    TASK_PROPOSAL_REQUESTED,
    TEAM_ASSIGNED,
    ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
    ASSIGNMENT_REVIEWED,
    JOIN_TEAM_REQUESTED,
    REQUEST_DENIED,
    ASSIGNMENT_MILESTONE_CREATED,
    TOPIC_CREATED,
    RESOURCE_CREATED
  }

  public enum TargetType {
    REQUEST,
    TEAM,
    TASK,
    ASSIGNMENT,
    ASSIGNMENT_PROGRESS_REVIEW,
    MILESTONE,
    TOPIC,
    RESOURCE
  }
}
