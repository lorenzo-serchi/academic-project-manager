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
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;

public record TaskEntityDto(
    // non-optional fields
    long id,
    @Nonnull TaskIdExt taskId,
    @Nonnull TaskTitle title,
    @Nonnull String statementSummary,
    @Nonnull TaskStatus taskStatus,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    short pendingRequestsCount,
    // optional fields
    @Nullable SpaceMemberEntityDto creator,
    @Nullable AssignmentEntityDto assignment,
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceName spaceName,
    @Nullable CursoredPage<LabelEntityDto> labels)
    implements EntityDto {

  private TaskEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.taskId,
        builder.title,
        builder.statementSummary,
        builder.taskStatus,
        builder.createdAt,
        builder.modifiedAt,
        builder.pendingRequestsCount,
        builder.creator,
        builder.assignment,
        builder.spaceId,
        builder.spaceName,
        builder.labels);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private TaskIdExt taskId;
    private TaskTitle title;
    private String statementSummary;
    private TaskStatus taskStatus;
    private Instant createdAt;
    private Instant modifiedAt;
    private short pendingRequestsCount;
    private SpaceMemberEntityDto creator;
    private AssignmentEntityDto assignment;
    private SpaceIdExt spaceId;
    private SpaceName spaceName;
    private CursoredPage<LabelEntityDto> labels;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder taskId(@Nonnull TaskIdExt taskId) {
      this.taskId = taskId;
      return this;
    }

    public Builder title(@Nonnull TaskTitle title) {
      this.title = title;
      return this;
    }

    public Builder statementSummary(@Nonnull String statementSummary) {
      this.statementSummary = statementSummary;
      return this;
    }

    public Builder status(@Nonnull TaskStatus taskStatus) {
      this.taskStatus = taskStatus;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder pendingRequestsCount(short pendingRequestsCount) {
      this.pendingRequestsCount = pendingRequestsCount;
      return this;
    }

    public Builder creator(@Nullable SpaceMemberEntityDto creator) {
      this.creator = creator;
      return this;
    }

    public Builder assignment(@Nullable AssignmentEntityDto assignment) {
      this.assignment = assignment;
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

    public Builder labels(@Nullable CursoredPage<LabelEntityDto> labels) {
      this.labels = labels;
      return this;
    }

    public TaskEntityDto build() {
      return new TaskEntityDto(this);
    }
  }
}
