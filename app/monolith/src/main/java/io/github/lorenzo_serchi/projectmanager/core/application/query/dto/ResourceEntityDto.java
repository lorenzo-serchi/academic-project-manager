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
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.FolderType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;

public record ResourceEntityDto(
    // non-optional fields
    long id,
    @Nonnull ResourceIdExt resourceId,
    @Nonnull Boolean folder,
    @Nullable FolderType folderType,
    @Nonnull ResourceName name,
    @Nonnull String fullPath,
    @Nullable String mediaType,
    @Nonnull Integer size,
    @Nonnull Instant createdAt,
    @Nonnull Byte childrenCount,
    @Nullable Instant deletedAt,
    @Nullable Instant archivedAt,
    // optional fields
    @Nullable SpaceMemberEntityDto creator,
    @Nullable AssignmentIdExt assignmentId,
    @Nullable AssignmentScore assignmentScore,
    @Nullable TaskTitle taskTitle,
    @Nullable CursoredPage<LabelEntityDto> labels,
    @Nullable CursoredPage<ResourceEntityDto> children,
    @Nullable ResourceIdExt parentFolderId,
    @Nullable CursoredPage<ResourceEntityDto> ancestors)
    implements EntityDto {

  private ResourceEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.resourceId,
        builder.folder,
        builder.folderType,
        builder.name,
        builder.fullPath,
        builder.mediaType,
        builder.size,
        builder.createdAt,
        builder.childrenCount,
        builder.deletedAt,
        builder.archivedAt,
        builder.creator,
        builder.assignmentId,
        builder.assignmentScore,
        builder.taskTitle,
        builder.labels,
        builder.children,
        builder.parentFolderId,
        builder.ancestors);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private ResourceIdExt resourceId;
    private Boolean folder;
    private FolderType folderType;
    private ResourceName name;
    private String fullPath;
    private String mediaType;
    private Integer size;
    private Instant createdAt;
    private Byte childrenCount;
    private Instant deletedAt;
    private Instant archivedAt;
    private SpaceMemberEntityDto creator;
    private AssignmentIdExt assignmentId;
    private AssignmentScore assignmentScore;
    private TaskTitle taskTitle;
    private CursoredPage<LabelEntityDto> labels;
    private CursoredPage<ResourceEntityDto> children;
    private ResourceIdExt parentFolderId;
    private CursoredPage<ResourceEntityDto> ancestors;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder resourceId(@Nonnull ResourceIdExt resourceId) {
      this.resourceId = resourceId;
      return this;
    }

    public Builder folder(boolean folder) {
      this.folder = folder;
      return this;
    }

    public Builder folderType(@Nullable FolderType folderType) {
      this.folderType = folderType;
      return this;
    }

    public Builder name(@Nonnull ResourceName name) {
      this.name = name;
      return this;
    }

    public Builder fullPath(@Nonnull String fullPath) {
      this.fullPath = fullPath;
      return this;
    }

    public Builder mediaType(@Nullable String mediaType) {
      this.mediaType = mediaType;
      return this;
    }

    public Builder size(int size) {
      this.size = size;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder childrenCount(byte childrenCount) {
      this.childrenCount = childrenCount;
      return this;
    }

    public Builder deletedAt(@Nullable Instant deletedAt) {
      this.deletedAt = deletedAt;
      return this;
    }

    public Builder archivedAt(@Nullable Instant archivedAt) {
      this.archivedAt = archivedAt;
      return this;
    }

    public Builder creator(@Nullable SpaceMemberEntityDto creator) {
      this.creator = creator;
      return this;
    }

    public Builder assignmentId(@Nullable AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder assignmentScore(@Nullable AssignmentScore assignmentScore) {
      this.assignmentScore = assignmentScore;
      return this;
    }

    public Builder taskTitle(@Nullable TaskTitle taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    public Builder labels(@Nullable CursoredPage<LabelEntityDto> labels) {
      this.labels = labels;
      return this;
    }

    public Builder children(@Nullable CursoredPage<ResourceEntityDto> children) {
      this.children = children;
      return this;
    }

    public Builder parentFolderId(@Nullable ResourceIdExt parentFolderId) {
      this.parentFolderId = parentFolderId;
      return this;
    }

    public Builder ancestors(@Nullable CursoredPage<ResourceEntityDto> ancestors) {
      this.ancestors = ancestors;
      return this;
    }

    public ResourceEntityDto build() {
      return new ResourceEntityDto(this);
    }
  }
}
