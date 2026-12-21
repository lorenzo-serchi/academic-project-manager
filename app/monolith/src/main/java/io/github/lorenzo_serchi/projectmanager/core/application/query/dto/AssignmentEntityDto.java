/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;

public record AssignmentEntityDto(
    // non-optional fields
    long id,
    @Nonnull AssignmentIdExt assignmentId,
    @Nonnull AssignmentProgress progress,
    @Nullable Instant endedAt,
    @Nullable AssignmentScore score,
    @Nonnull AssignmentStatus status,
    @Nonnull Instant lastActiveAt,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceName spaceName,
    @Nullable TeamEntityDto team,
    @Nullable CursoredPage<SpaceMemberEntityDto> advisors,
    @Nullable TaskEntityDto task,
    @Nullable CursoredPage<LabelEntityDto> labels)
    implements EntityDto {

  private AssignmentEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.assignmentId,
        builder.progress,
        builder.endedAt,
        builder.score,
        builder.status,
        builder.lastActiveAt,
        builder.createdAt,
        builder.spaceId,
        builder.spaceName,
        builder.team,
        builder.advisors,
        builder.task,
        builder.labels);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static class Builder {
    // non-optional fields
    private long id;
    private AssignmentIdExt assignmentId;
    private AssignmentProgress progress;
    private Instant endedAt;
    private AssignmentScore score;
    private AssignmentStatus status;
    private Instant lastActiveAt;
    private Instant createdAt;
    // optional fields
    private SpaceIdExt spaceId;
    private SpaceName spaceName;
    private TeamEntityDto team;
    private CursoredPage<SpaceMemberEntityDto> advisors;
    private TaskEntityDto task;
    private CursoredPage<LabelEntityDto> labels;

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder assignmentId(@Nonnull AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder progress(@Nonnull AssignmentProgress progress) {
      this.progress = progress;
      return this;
    }

    public Builder endedAt(@Nullable Instant endedAt) {
      this.endedAt = endedAt;
      return this;
    }

    public Builder score(@Nullable AssignmentScore score) {
      this.score = score;
      return this;
    }

    public Builder status(@Nonnull AssignmentStatus status) {
      this.status = status;
      return this;
    }

    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder spaceId(@Nullable SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder spaceName(@Nullable SpaceName spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public Builder team(@Nullable TeamEntityDto team) {
      this.team = team;
      return this;
    }

    public Builder advisors(@Nullable CursoredPage<SpaceMemberEntityDto> advisors) {
      this.advisors = advisors;
      return this;
    }

    public Builder task(@Nullable TaskEntityDto task) {
      this.task = task;
      return this;
    }

    public Builder labels(@Nullable CursoredPage<LabelEntityDto> labels) {
      this.labels = labels;
      return this;
    }

    public AssignmentEntityDto build() {
      return new AssignmentEntityDto(this);
    }
  }
}
