/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMembersCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Assignment", description = "A task assignment in a space.")
@JsonDeserialize(builder = AssignmentDto.Builder.class)
public class AssignmentDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String PROGRESS_KEY = "progress";
  public static final String ENDED_AT_KEY = "endedAt";
  public static final String SCORE_KEY = "score";
  public static final String STATUS_KEY = "status";
  public static final String LAST_ACTIVE_AT_KEY = "lastActiveAt";
  public static final String CREATED_AT_KEY = "createdAt";
  // optional fields
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String TEAM_KEY = "team";
  public static final String ADVISORS_KEY = "advisors";
  public static final String TASK_KEY = "task";
  public static final String LABELS_KEY = "labels";

  @Schema(description = "Identifier of the assignment.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Progress of the assignment.")
  @JsonProperty(PROGRESS_KEY)
  @Min(
      value = AssignmentProgress.MIN_PROGRESS_PERCENTAGE,
      message = "{assignment.dto.progress.too_low}")
  @Max(
      value = AssignmentProgress.MAX_PROGRESS_PERCENTAGE,
      message = "{assignment.dto.progress.too_high}")
  @NotNull(message = "{assignment.dto.progress.required}")
  private final Byte progress;

  @Schema(
      description = "End date of the assignment.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(ENDED_AT_KEY)
  private final Instant endedAt;

  @Schema(description = "Score given to the assignment.", required = true, nullable = true)
  @JsonProperty(SCORE_KEY)
  private final AssignmentScoreDto score;

  @Schema(description = "Status of the assignment.")
  @JsonProperty(STATUS_KEY)
  @NotNull(message = "{assignment.dto.status.required}")
  private final AssignmentStatusDto status;

  @Schema(description = "Last active date of the assignment.", readOnly = true)
  @JsonProperty(LAST_ACTIVE_AT_KEY)
  private final @NotNull Instant lastActiveAt;

  @Schema(description = "Creation date of the assignment.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Identifier of the space this assignment belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceId;

  @Schema(
      description = "Name of the space this assignment belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceName;

  @Schema(
      description = "Assigned team (optional field).",
      implementation = TeamDto.class,
      readOnly = true)
  @JsonProperty(TEAM_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<TeamDto> team;

  @Schema(
      description = "First page of advisors advising the assignment (optional field).",
      implementation = SpaceMembersCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(ADVISORS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid SpaceMemberDto>> advisors;

  @Schema(
      description = "Task that this is an assignment of (optional field).",
      implementation = TaskDto.class,
      readOnly = true)
  @JsonProperty(TASK_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid TaskDto> task;

  @Schema(
      description = "First page of labels added to the associated task (optional field).",
      implementation = LabelsCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(LABELS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid LabelDto>> labels;

  @JsonIgnore private final AssignmentCapabilities<DomainCapability> domainCapabilities;

  private AssignmentDto(@Nonnull Builder builder) {
    id = builder.id;
    progress = builder.progress;
    endedAt = builder.endedAt;
    score = builder.score;
    status = builder.status;
    lastActiveAt = builder.lastActiveAt;
    createdAt = builder.createdAt;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
    team = builder.team;
    advisors = builder.advisors;
    task = builder.task;
    labels = builder.labels;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public byte progress() {
    return progress;
  }

  public @Nullable Instant endedAt() {
    return endedAt;
  }

  public @Nullable AssignmentScoreDto score() {
    return score;
  }

  public @Nonnull AssignmentStatusDto status() {
    return status;
  }

  public @Nonnull Instant lastActiveAt() {
    return lastActiveAt;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable NonNullableOptionalField<String> spaceId() {
    return spaceId;
  }

  public @Nullable NonNullableOptionalField<String> spaceName() {
    return spaceName;
  }

  public @Nullable NonNullableOptionalField<TeamDto> team() {
    return team;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<SpaceMemberDto>> advisors() {
    return advisors;
  }

  public @Nullable NonNullableOptionalField<TaskDto> task() {
    return task;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<LabelDto>> labels() {
    return labels;
  }

  @JsonIgnore
  public AssignmentCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        progress,
        endedAt,
        score,
        status,
        lastActiveAt,
        createdAt,
        spaceId,
        spaceName,
        team,
        advisors,
        task,
        labels,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(progress, that.progress)
        && Objects.equals(endedAt, that.endedAt)
        && Objects.equals(score, that.score)
        && Objects.equals(status, that.status)
        && Objects.equals(lastActiveAt, that.lastActiveAt)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName)
        && Objects.equals(team, that.team)
        && Objects.equals(advisors, that.advisors)
        && Objects.equals(task, that.task)
        && Objects.equals(labels, that.labels)
        && Objects.equals(domainCapabilities, that.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private Byte progress;
    private Instant endedAt;
    private AssignmentScoreDto score;
    private AssignmentStatusDto status;
    private Instant lastActiveAt;
    private Instant createdAt;
    private NonNullableOptionalField<String> spaceId;
    private NonNullableOptionalField<String> spaceName;
    private NonNullableOptionalField<TeamDto> team;
    private NonNullableOptionalField<CursoredPageDto<SpaceMemberDto>> advisors;
    private NonNullableOptionalField<TaskDto> task;
    private NonNullableOptionalField<CursoredPageDto<LabelDto>> labels;
    private AssignmentCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(PROGRESS_KEY)
    public Builder progress(@Nonnull Byte progress) {
      this.progress = progress;
      return this;
    }

    @JsonProperty(ENDED_AT_KEY)
    public Builder endedAt(@Nullable Instant endedAt) {
      this.endedAt = endedAt;
      return this;
    }

    @JsonProperty(SCORE_KEY)
    public Builder score(@Nullable AssignmentScoreDto score) {
      this.score = score;
      return this;
    }

    @JsonProperty(STATUS_KEY)
    public Builder status(@Nonnull AssignmentStatusDto status) {
      this.status = status;
      return this;
    }

    @JsonProperty(LAST_ACTIVE_AT_KEY)
    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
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

    @JsonProperty(TEAM_KEY)
    public Builder team(@Nonnull TeamDto team) {
      this.team = OptionalField.of(team);
      return this;
    }

    @JsonProperty(ADVISORS_KEY)
    public Builder advisors(@Nonnull CursoredPageDto<SpaceMemberDto> advisors) {
      this.advisors = OptionalField.of(advisors);
      return this;
    }

    @JsonProperty(TASK_KEY)
    public Builder task(@Nonnull TaskDto task) {
      this.task = OptionalField.of(task);
      return this;
    }

    @JsonProperty(LABELS_KEY)
    public Builder labels(@Nonnull CursoredPageDto<LabelDto> labels) {
      this.labels = OptionalField.of(labels);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nonnull AssignmentCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull AssignmentDto build() {
      return new AssignmentDto(this);
    }
  }
}
