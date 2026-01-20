/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentScoreDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceSummaryDto.Builder;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ResourceSummary", description = "Essential information of a resource (read-only).")
@JsonDeserialize(builder = Builder.class)
public class ResourceSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the resource.", readOnly = true)
  private final @NotNull String id;

  @Schema(
      description = "Identifier of the assignment that the resource belongs to.",
      readOnly = true)
  private final @NotNull String assignmentId;

  @Schema(
      description = "Score given to the assignment that the resource belongs to.",
      readOnly = true)
  private final AssignmentScoreDto assignmentScore;

  @Schema(
      description = "Title of the task of the assignment that the resource belongs to.",
      readOnly = true)
  private final @NotNull String taskTitle;

  @Schema(description = "Flag that signals whether a resource is a folder or not.", readOnly = true)
  private final @NotNull Boolean folder;

  @Schema(description = "Name of the resource.", readOnly = true)
  private final @NotNull String name;

  @Schema(
      description = "Absolute path of the resource in the virtual file-system.",
      readOnly = true)
  private final @NotNull String path;

  @Schema(description = "MIME type of the resource.", readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final String mediaType;

  @Schema(description = "The size in bytes of the resource.", readOnly = true)
  private final @NotNull Integer size;

  @Schema(description = "Labels added to the resource.", readOnly = true)
  private final @NotNull Set<LabelSummaryDto> labels;

  @Schema(description = "Creator of the resource.", readOnly = true)
  private final @NotNull SpaceMemberSummaryDto creator;

  @Schema(description = "Creation date of the resource.", readOnly = true)
  private final @NotNull Instant createdAt;

  private ResourceSummaryDto(Builder builder) {
    id = builder.id;
    assignmentId = builder.assignmentId;
    assignmentScore = builder.assignmentScore;
    taskTitle = builder.taskTitle;
    folder = builder.folder;
    name = builder.name;
    path = builder.path;
    mediaType = builder.mediaType;
    size = builder.size;
    labels = builder.labels;
    creator = builder.creator;
    createdAt = builder.createdAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getAssignmentId() {
    return assignmentId;
  }

  public @Nullable AssignmentScoreDto getAssignmentScore() {
    return assignmentScore;
  }

  public @Nonnull String getTaskTitle() {
    return taskTitle;
  }

  public @Nonnull Boolean getFolder() {
    return folder;
  }

  public @Nonnull String getName() {
    return name;
  }

  public @Nonnull String getPath() {
    return path;
  }

  public @Nullable String getMediaType() {
    return mediaType;
  }

  public @Nonnull Integer getSize() {
    return size;
  }

  public @Nonnull Set<LabelSummaryDto> getLabels() {
    return labels;
  }

  public @Nonnull SpaceMemberSummaryDto getCreator() {
    return creator;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceSummaryDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(assignmentId, that.assignmentId)
        && Objects.equals(assignmentScore, that.assignmentScore)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(folder, that.folder)
        && Objects.equals(name, that.name)
        && Objects.equals(path, that.path)
        && Objects.equals(mediaType, that.mediaType)
        && Objects.equals(size, that.size)
        && Objects.equals(labels, that.labels)
        && Objects.equals(creator, that.creator)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        assignmentId,
        assignmentScore,
        taskTitle,
        folder,
        name,
        path,
        mediaType,
        size,
        labels,
        creator,
        createdAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String assignmentId;
    private AssignmentScoreDto assignmentScore;
    private String taskTitle;
    private Boolean folder;
    private String name;
    private String path;
    private String mediaType;
    private Integer size;
    private Set<LabelSummaryDto> labels = new HashSet<>();
    private SpaceMemberSummaryDto creator;
    private Instant createdAt;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder assignmentId(@Nonnull String assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder assignmentScore(@Nullable AssignmentScoreDto assignmentScore) {
      this.assignmentScore = assignmentScore;
      return this;
    }

    public Builder taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    public Builder folder(@Nonnull Boolean folder) {
      this.folder = folder;
      return this;
    }

    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    public Builder path(@Nonnull String path) {
      this.path = path;
      return this;
    }

    public Builder mediaType(@Nullable String mediaType) {
      this.mediaType = mediaType;
      return this;
    }

    public Builder size(@Nonnull Integer size) {
      this.size = size;
      return this;
    }

    public Builder labels(@Nonnull Set<LabelSummaryDto> labels) {
      this.labels = labels;
      return this;
    }

    public Builder creator(@Nonnull SpaceMemberSummaryDto creator) {
      this.creator = creator;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public ResourceSummaryDto build() {
      return new ResourceSummaryDto(this);
    }
  }
}
