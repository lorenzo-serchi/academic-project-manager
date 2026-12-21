/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out;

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
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Task", description = "A task in a space.")
@JsonDeserialize(builder = TaskDto.Builder.class)
public class TaskDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String TITLE_KEY = "title";
  public static final String STATEMENT_KEY = "statement";
  public static final String STATUS_KEY = "status";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String MODIFIED_AT_KEY = "modifiedAt";
  public static final String PENDING_REQUESTS_COUNT_KEY = "pendingRequestsCount";
  // optional fields
  public static final String CREATOR_KEY = "creator";
  public static final String ASSIGNMENT_KEY = "assignment";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String LABELS_KEY = "labels";

  @Schema(description = "Identifier of the task.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Title of the task.")
  @JsonProperty(TITLE_KEY)
  @NotBlank(message = "{task.dto.title.blank}")
  @Size(max = TaskTitle.MAX_LENGTH, message = "{task.dto.title.too_long}")
  private final String title;

  @Schema(description = "Statement of the task.")
  @JsonProperty(STATEMENT_KEY)
  @NotNull(message = "{task.dto.statement.required}")
  @Size(max = TaskStatement.MAX_LENGTH, message = "{task.dto.statement.too_long}")
  private final String statement;

  @Schema(description = "Status of the task.")
  @JsonProperty(STATUS_KEY)
  @NotNull(message = "{task.dto.status.required}")
  private final TaskStatusDto status;

  @Schema(description = "Creation date the task.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Last modification date of the task.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(MODIFIED_AT_KEY)
  private final Instant modifiedAt;

  @Schema(description = "Number of teams that are actively requesting the task.", readOnly = true)
  @JsonProperty(PENDING_REQUESTS_COUNT_KEY)
  private final @NotNull Short pendingRequestsCount;

  @Schema(
      description = "Creator of the task, with user information included (optional field).",
      implementation = SpaceMemberDto.class,
      readOnly = true)
  @JsonProperty(CREATOR_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid SpaceMemberDto> creator;

  @Schema(
      description = "The assignment associated with the task (optional field).",
      implementation = AssignmentDto.class,
      readOnly = true)
  @JsonProperty(ASSIGNMENT_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<@Valid AssignmentDto> assignment;

  @Schema(
      description = "Identifier of the space this task belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceId;

  @Schema(
      description = "Name of the space this task belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceName;

  @Schema(
      description = "The first page of labels added to the task (optional field).",
      implementation = LabelsCursoredPageDto.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  @JsonProperty(LABELS_KEY)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid LabelDto>> labels;

  @JsonIgnore private final TaskCapabilities<DomainCapability> domainCapabilities;

  private TaskDto(@Nonnull Builder builder) {
    id = builder.id;
    title = builder.title;
    statement = builder.statement;
    status = builder.status;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    pendingRequestsCount = builder.pendingRequestsCount;
    creator = builder.creator;
    assignment = builder.assignment;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
    labels = builder.labels;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String title() {
    return title;
  }

  public @Nonnull String statement() {
    return statement;
  }

  public @Nonnull TaskStatusDto status() {
    return status;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nonnull Instant modifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Short pendingRequestsCount() {
    return pendingRequestsCount;
  }

  public @Nullable NonNullableOptionalField<SpaceMemberDto> creator() {
    return creator;
  }

  public @Nullable NullableOptionalField<AssignmentDto> assignment() {
    return assignment;
  }

  public @Nullable NonNullableOptionalField<String> spaceId() {
    return spaceId;
  }

  public @Nullable NonNullableOptionalField<String> spaceName() {
    return spaceName;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<LabelDto>> labels() {
    return labels;
  }

  public @Nullable TaskCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        title,
        statement,
        status,
        createdAt,
        modifiedAt,
        pendingRequestsCount,
        creator,
        assignment,
        spaceId,
        spaceName,
        labels,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskDto taskDto)) return false;
    return Objects.equals(id, taskDto.id)
        && Objects.equals(title, taskDto.title)
        && Objects.equals(statement, taskDto.statement)
        && Objects.equals(status, taskDto.status)
        && Objects.equals(createdAt, taskDto.createdAt)
        && Objects.equals(modifiedAt, taskDto.modifiedAt)
        && Objects.equals(pendingRequestsCount, taskDto.pendingRequestsCount)
        && Objects.equals(creator, taskDto.creator)
        && Objects.equals(assignment, taskDto.assignment)
        && Objects.equals(spaceId, taskDto.spaceId)
        && Objects.equals(spaceName, taskDto.spaceName)
        && Objects.equals(labels, taskDto.labels)
        && Objects.equals(domainCapabilities, taskDto.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String title;
    private String statement;
    private TaskStatusDto status;
    private Instant createdAt;
    private Instant modifiedAt;
    private Short pendingRequestsCount;
    private NonNullableOptionalField<SpaceMemberDto> creator;
    private NullableOptionalField<AssignmentDto> assignment;
    private NonNullableOptionalField<String> spaceId;
    private NonNullableOptionalField<String> spaceName;
    private NonNullableOptionalField<CursoredPageDto<LabelDto>> labels;
    private TaskCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(TITLE_KEY)
    public Builder title(@Nonnull String title) {
      this.title = title;
      return this;
    }

    @JsonProperty(STATEMENT_KEY)
    public Builder statement(@Nonnull String statement) {
      this.statement = statement;
      return this;
    }

    @JsonProperty(STATUS_KEY)
    public Builder status(@Nonnull TaskStatusDto status) {
      this.status = status;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(MODIFIED_AT_KEY)
    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    @JsonProperty(PENDING_REQUESTS_COUNT_KEY)
    public Builder pendingRequestsCount(@Nonnull Short pendingRequestsCount) {
      this.pendingRequestsCount = pendingRequestsCount;
      return this;
    }

    @JsonProperty(CREATOR_KEY)
    public Builder creator(@Nonnull SpaceMemberDto creator) {
      this.creator = OptionalField.of(creator);
      return this;
    }

    @JsonProperty(ASSIGNMENT_KEY)
    public Builder assignment(@Nullable AssignmentDto assignment) {
      this.assignment = OptionalField.ofNullable(assignment);
      return this;
    }

    @JsonProperty(SPACE_ID_KEY)
    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = OptionalField.of(spaceId);
      return this;
    }

    @JsonProperty(SPACE_NAME_KEY)
    public Builder spaceName(@Nonnull String spaceName) {
      this.spaceName = OptionalField.of(spaceName);
      return this;
    }

    @JsonProperty(LABELS_KEY)
    public Builder labels(@Nonnull CursoredPageDto<LabelDto> labels) {
      this.labels = OptionalField.of(labels);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nullable TaskCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull TaskDto build() {
      return new TaskDto(this);
    }
  }
}
