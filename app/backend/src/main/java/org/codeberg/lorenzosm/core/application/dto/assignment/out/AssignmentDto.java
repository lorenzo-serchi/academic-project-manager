/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Assignment", description = "A task assignment in a space.")
@JsonDeserialize(builder = AssignmentDto.Builder.class)
public class AssignmentDto implements ApplicationDto {

  public static final String ID_KEY = "id";
  public static final String TASK_ID_KEY = "taskId";
  public static final String TASK_TITLE_KEY = "taskTitle";
  public static final String TEAM_KEY = "team";
  public static final String ADVISORS_KEY = "advisors";
  public static final String PROGRESS_KEY = "progress";
  public static final String ENDED_AT_KEY = "endedAt";
  public static final String SCORE_KEY = "score";
  public static final String PUBLISHED_KEY = "published";
  public static final String LAST_ACTIVE_AT_KEY = "lastActiveAt";
  public static final String CREATED_AT_KEY = "createdAt";

  @Schema(description = "Identifier of the assignment.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of the task this is an assignment of.", readOnly = true)
  private final @NotNull String taskId;

  @Schema(description = "Name of the task this is an assignment of.", readOnly = true)
  private final @NotNull String taskTitle;

  @Schema(description = "Assigned team.", readOnly = true)
  private final @NotNull TeamDto team;

  @Schema(
      description = "Summary information of the advisors advising the assignment.",
      readOnly = true)
  private final @NotNull Set<SpaceMemberSummaryDto> advisors;

  @Schema(description = "Progress of the assignment.")
  @Min(
      value = AssignmentProgress.MIN_PROGRESS_PERCENTAGE,
      message = "{assignment.dto.progress.too_low}")
  @Max(
      value = AssignmentProgress.MAX_PROGRESS_PERCENTAGE,
      message = "{assignment.dto.progress.too_high}")
  @NotNull(message = "{assignment.dto.progress.required}")
  private final Byte progress;

  @Schema(description = "End date of the assignment.", readOnly = true)
  private final Instant endedAt;

  @Schema(description = "Score given to the assignment.")
  private final AssignmentScoreDto score;

  @Schema(description = "Published status of the assignment.")
  @NotNull(message = "{assignment.dto.published.required}")
  private final Boolean published;

  @Schema(description = "Last active date of the assignment.", readOnly = true)
  private final @NotNull Instant lastActiveAt;

  @Schema(description = "Creation date of the assignment.", readOnly = true)
  private final @NotNull Instant createdAt;

  private AssignmentDto(Builder builder) {
    id = builder.id;
    taskId = builder.taskId;
    taskTitle = builder.taskTitle;
    team = builder.team;
    advisors = Set.copyOf(builder.advisors);
    progress = builder.progress;
    endedAt = builder.endedAt;
    score = builder.score;
    published = builder.published;
    lastActiveAt = builder.lastActiveAt;
    createdAt = builder.createdAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(taskId, that.taskId)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(team, that.team)
        && Objects.equals(advisors, that.advisors)
        && Objects.equals(progress, that.progress)
        && Objects.equals(endedAt, that.endedAt)
        && Objects.equals(score, that.score)
        && Objects.equals(published, that.published)
        && Objects.equals(lastActiveAt, that.lastActiveAt)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        taskId,
        taskTitle,
        team,
        advisors,
        progress,
        endedAt,
        score,
        published,
        lastActiveAt,
        createdAt);
  }

  @JsonProperty(ID_KEY)
  public @Nonnull String getId() {
    return id;
  }

  @JsonProperty(TASK_ID_KEY)
  public @Nonnull String getTaskId() {
    return taskId;
  }

  @JsonProperty(TASK_TITLE_KEY)
  public @Nonnull String getTaskTitle() {
    return taskTitle;
  }

  @JsonProperty(TEAM_KEY)
  public @Nonnull TeamDto getTeam() {
    return team;
  }

  @JsonProperty(ADVISORS_KEY)
  public @Nonnull Set<SpaceMemberSummaryDto> getAdvisors() {
    return advisors;
  }

  @JsonProperty(PROGRESS_KEY)
  public @Nonnull Byte getProgress() {
    return progress;
  }

  @JsonProperty(ENDED_AT_KEY)
  public @Nullable Instant getEndedAt() {
    return endedAt;
  }

  @JsonProperty(SCORE_KEY)
  public @Nullable AssignmentScoreDto getScore() {
    return score;
  }

  @JsonProperty(PUBLISHED_KEY)
  public @Nonnull Boolean getPublished() {
    return published;
  }

  @JsonProperty(LAST_ACTIVE_AT_KEY)
  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  @JsonProperty(CREATED_AT_KEY)
  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String taskId;
    private String taskTitle;
    private TeamDto team;
    private Set<SpaceMemberSummaryDto> advisors = new HashSet<>();
    private Byte progress;
    private Instant endedAt;
    private AssignmentScoreDto score;
    private Boolean published;
    private Instant lastActiveAt;
    private Instant createdAt;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(TASK_ID_KEY)
    public Builder taskId(@Nonnull String taskId) {
      this.taskId = taskId;
      return this;
    }

    @JsonProperty(TASK_TITLE_KEY)
    public Builder taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    @JsonProperty(TEAM_KEY)
    public Builder team(@Nonnull TeamDto team) {
      this.team = team;
      return this;
    }

    @JsonProperty(ADVISORS_KEY)
    public Builder advisors(@Nonnull Set<SpaceMemberSummaryDto> advisors) {
      this.advisors = advisors;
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

    @JsonProperty(PUBLISHED_KEY)
    public Builder published(@Nonnull Boolean published) {
      this.published = published;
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

    public AssignmentDto build() {
      return new AssignmentDto(this);
    }
  }
}
