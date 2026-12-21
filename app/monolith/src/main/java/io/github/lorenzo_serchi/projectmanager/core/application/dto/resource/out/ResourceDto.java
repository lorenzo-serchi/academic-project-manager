/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentScoreDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Resource", description = "A resource in a space.")
@JsonDeserialize(builder = ResourceDto.Builder.class)
public class ResourceDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String IS_FOLDER_KEY = "folder";
  public static final String FOLDER_TYPE_KEY = "folderType";
  public static final String NAME_KEY = "name";
  public static final String PATH_KEY = "path";
  public static final String MEDIA_TYPE_KEY = "mediaType";
  public static final String SIZE_KEY = "size";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String CHILDREN_COUNT_KEY = "childrenCount";
  public static final String DELETED_AT_KEY = "deletedAt";
  public static final String ARCHIVED_AT_KEY = "archivedAt";
  // optional fields
  public static final String CREATOR_KEY = "creator";
  public static final String ASSIGNMENT_ID_KEY = "assignmentId";
  public static final String ASSIGNMENT_SCORE_KEY = "assignmentScore";
  public static final String TASK_TITLE_KEY = "taskTitle";
  public static final String LABELS_KEY = "labels";
  public static final String CHILDREN_KEY = "children";
  public static final String PARENT_FOLDER_ID_KEY = "parentFolderId";
  public static final String ANCESTORS_KEY = "ancestors";

  @Schema(description = "Identifier of the resource.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Flag that signals whether a resource is a folder or not.", required = true)
  @JsonProperty(IS_FOLDER_KEY)
  private final @NotNull Boolean folder;

  @Schema(description = "Type of the folder.", required = true, nullable = true, readOnly = true)
  @JsonProperty(FOLDER_TYPE_KEY)
  @JsonInclude(Include.NON_NULL)
  private final FolderTypeDto folderType;

  @Schema(description = "Name of the resource.")
  @JsonProperty(NAME_KEY)
  @NotBlank(message = "{resource.dto.name.blank}")
  @Size(max = ResourceName.MAX_LENGTH, message = "{resource.dto.name.too_long}")
  @Pattern(regexp = ResourceName.ALLOWED_REGEX, message = "{resource.dto.name.invalid}")
  private final @NotNull String name;

  // TODO [api] when a text search query is provided, the path should be highlighted with the
  //  relevant parts for the client. Ideally this would be done in the DB next to the matching
  //  function.
  @Schema(
      description = "Absolute full path of the resource in the virtual file-system.",
      readOnly = true)
  @JsonProperty(PATH_KEY)
  private final @NotNull String path;

  @Schema(description = "Media type of the resource.", readOnly = true)
  @JsonProperty(MEDIA_TYPE_KEY)
  @JsonInclude(Include.NON_NULL)
  private final String mediaType;

  @Schema(description = "The size in bytes of the resource.", required = true, readOnly = true)
  @JsonProperty(SIZE_KEY)
  private final @NotNull Integer size;

  @Schema(description = "Creation date of the resource.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(description = "Number of children of the resource.", required = true, readOnly = true)
  @JsonProperty(CHILDREN_COUNT_KEY)
  private final @NotNull Byte childrenCount;

  // TODO [api] add commentsCount

  @Schema(
      description = "Deletion date of the resource.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(DELETED_AT_KEY)
  private final Instant deletedAt;

  @Schema(
      description = "Archival date of the resource.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(ARCHIVED_AT_KEY)
  private final Instant archivedAt;

  @Schema(
      description = "Creator of the resource, with user information included (optional field).",
      implementation = SpaceMemberDto.class,
      readOnly = true)
  @JsonProperty(CREATOR_KEY)
  private final NonNullableOptionalField<@Valid SpaceMemberDto> creator;

  @Schema(
      description = "Identifier of the assignment that the resource belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(ASSIGNMENT_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> assignmentId;

  @Schema(
      description = "Score given to the assignment that the resource belongs to (optional field).",
      implementation = AssignmentScoreDto.class,
      readOnly = true)
  @JsonProperty(ASSIGNMENT_SCORE_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<@Valid AssignmentScoreDto> assignmentScore;

  @Schema(
      description =
          "Title of the task of the assignment that the resource belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(TASK_TITLE_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> taskTitle;

  @Schema(
      description = "First page of labels added to the resource (optional field).",
      implementation = LabelsCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(LABELS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid LabelDto>> labels;

  @Schema(
      description = "First page of children resources of the folder (optional field).",
      implementation = ResourcesCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(CHILDREN_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid ResourceDto>> children;

  // TODO [api] add validation (to allow patch for move operation)
  @Schema(
      description = "Identifier of the parent folder (optional field).",
      nullable = true,
      implementation = String.class)
  @JsonProperty(PARENT_FOLDER_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<String> parentFolderId;

  @Schema(
      description = "Ancestor folders (optional field).",
      implementation = ResourcesCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(ANCESTORS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid ResourceDto>> ancestors;

  @JsonIgnore private final ResourceCapabilities<DomainCapability> domainCapabilities;

  private ResourceDto(@Nonnull Builder builder) {
    id = builder.id;
    folder = builder.folder;
    folderType = builder.folderType;
    name = builder.name;
    path = builder.path;
    mediaType = builder.mediaType;
    size = builder.size;
    createdAt = builder.createdAt;
    childrenCount = builder.childrenCount;
    deletedAt = builder.deletedAt;
    archivedAt = builder.archivedAt;
    creator = builder.creator;
    assignmentId = builder.assignmentId;
    assignmentScore = builder.assignmentScore;
    taskTitle = builder.taskTitle;
    labels = builder.labels;
    children = builder.children;
    parentFolderId = builder.parentFolderId;
    ancestors = builder.ancestors;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public boolean folder() {
    return folder;
  }

  public @Nullable FolderTypeDto folderType() {
    return folderType;
  }

  public @Nonnull String name() {
    return name;
  }

  public @Nonnull String path() {
    return path;
  }

  public @Nullable String mediaType() {
    return mediaType;
  }

  public int size() {
    return size;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public byte childrenCount() {
    return childrenCount;
  }

  public @Nullable Instant deletedAt() {
    return deletedAt;
  }

  public @Nullable Instant archivedAt() {
    return archivedAt;
  }

  public @Nullable NonNullableOptionalField<SpaceMemberDto> creator() {
    return creator;
  }

  public @Nullable NonNullableOptionalField<String> assignmentId() {
    return assignmentId;
  }

  public @Nullable NullableOptionalField<AssignmentScoreDto> assignmentScore() {
    return assignmentScore;
  }

  public @Nullable NonNullableOptionalField<String> taskTitle() {
    return taskTitle;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<LabelDto>> labels() {
    return labels;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<ResourceDto>> children() {
    return children;
  }

  public @Nullable NullableOptionalField<String> parentFolderId() {
    return parentFolderId;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<ResourceDto>> ancestors() {
    return ancestors;
  }

  public @Nullable ResourceCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        folder,
        folderType,
        name,
        path,
        mediaType,
        size,
        createdAt,
        childrenCount,
        deletedAt,
        archivedAt,
        creator,
        assignmentId,
        assignmentScore,
        taskTitle,
        labels,
        children,
        parentFolderId,
        ancestors,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(folder, that.folder)
        && folderType == that.folderType
        && Objects.equals(name, that.name)
        && Objects.equals(path, that.path)
        && Objects.equals(mediaType, that.mediaType)
        && Objects.equals(size, that.size)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(childrenCount, that.childrenCount)
        && Objects.equals(deletedAt, that.deletedAt)
        && Objects.equals(archivedAt, that.archivedAt)
        && Objects.equals(creator, that.creator)
        && Objects.equals(assignmentId, that.assignmentId)
        && Objects.equals(assignmentScore, that.assignmentScore)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(labels, that.labels)
        && Objects.equals(children, that.children)
        && Objects.equals(parentFolderId, that.parentFolderId)
        && Objects.equals(ancestors, that.ancestors)
        && Objects.equals(domainCapabilities, that.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private Boolean folder;
    private FolderTypeDto folderType;
    private String name;
    private String path;
    private String mediaType;
    private Integer size;
    private Instant createdAt;
    private Byte childrenCount;
    private Instant deletedAt;
    private Instant archivedAt;
    private NonNullableOptionalField<SpaceMemberDto> creator;
    private NonNullableOptionalField<String> assignmentId;
    private NullableOptionalField<AssignmentScoreDto> assignmentScore;
    private NonNullableOptionalField<String> taskTitle;
    private NonNullableOptionalField<CursoredPageDto<LabelDto>> labels;
    private NonNullableOptionalField<CursoredPageDto<ResourceDto>> children;
    private NullableOptionalField<String> parentFolderId;
    private NonNullableOptionalField<CursoredPageDto<ResourceDto>> ancestors;
    private ResourceCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(IS_FOLDER_KEY)
    public Builder folder(@Nonnull Boolean folder) {
      this.folder = folder;
      return this;
    }

    @JsonProperty(FOLDER_TYPE_KEY)
    public Builder folderType(@Nullable FolderTypeDto folderType) {
      this.folderType = folderType;
      return this;
    }

    @JsonProperty(NAME_KEY)
    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    @JsonProperty(PATH_KEY)
    public Builder path(@Nonnull String path) {
      this.path = path;
      return this;
    }

    @JsonProperty(MEDIA_TYPE_KEY)
    public Builder mediaType(@Nullable String mediaType) {
      this.mediaType = mediaType;
      return this;
    }

    @JsonProperty(SIZE_KEY)
    public Builder size(@Nonnull Integer size) {
      this.size = size;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(CHILDREN_COUNT_KEY)
    public Builder childrenCount(@Nonnull Byte childrenCount) {
      this.childrenCount = childrenCount;
      return this;
    }

    @JsonProperty(DELETED_AT_KEY)
    public Builder deletedAt(@Nullable Instant deletedAt) {
      this.deletedAt = deletedAt;
      return this;
    }

    @JsonProperty(ARCHIVED_AT_KEY)
    public Builder archivedAt(@Nullable Instant archivedAt) {
      this.archivedAt = archivedAt;
      return this;
    }

    @JsonProperty(CREATOR_KEY)
    public Builder creator(@Nonnull SpaceMemberDto creator) {
      this.creator = OptionalField.of(creator);
      return this;
    }

    @JsonProperty(ASSIGNMENT_ID_KEY)
    public Builder assignmentId(@Nonnull String assignmentId) {
      this.assignmentId = OptionalField.of(assignmentId);
      return this;
    }

    @JsonProperty(ASSIGNMENT_SCORE_KEY)
    public Builder assignmentScore(@Nullable AssignmentScoreDto assignmentScore) {
      this.assignmentScore = OptionalField.ofNullable(assignmentScore);
      return this;
    }

    @JsonProperty(TASK_TITLE_KEY)
    public Builder taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = OptionalField.of(taskTitle);
      return this;
    }

    @JsonProperty(LABELS_KEY)
    public Builder labels(@Nonnull CursoredPageDto<LabelDto> labels) {
      this.labels = OptionalField.of(labels);
      return this;
    }

    @JsonProperty(CHILDREN_KEY)
    public Builder children(@Nonnull CursoredPageDto<ResourceDto> children) {
      this.children = OptionalField.of(children);
      return this;
    }

    @JsonProperty(PARENT_FOLDER_ID_KEY)
    public Builder parentFolderId(@Nullable String parentFolderId) {
      this.parentFolderId = OptionalField.ofNullable(parentFolderId);
      return this;
    }

    @JsonProperty(ANCESTORS_KEY)
    public Builder ancestors(@Nonnull CursoredPageDto<ResourceDto> ancestors) {
      this.ancestors = OptionalField.of(ancestors);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nullable ResourceCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull ResourceDto build() {
      return new ResourceDto(this);
    }
  }
}
