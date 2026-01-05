/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Assignment", description = "A task assignment in a space.")
@JsonDeserialize(builder = AssignmentDto.Builder.class)
public class AssignmentDto implements ApplicationDto {

  @Schema(description = "Identifier of the task this is an assignment of.", readOnly = true)
  private final @NotNull String taskId;

  @Schema(description = "Assigned team.", readOnly = true)
  private final @NotNull TeamDto team;

  @Schema(description = "Summary information of the advisors advising the assignment.", readOnly = true)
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

  @Schema(description = "Score given to the assignment.", readOnly = true)
  private final AssignmentScoreDto score;

  @Schema(description = "Published status of the assignment.")
  @NotNull(message = "{assignment.dto.published.required}")
  private final Boolean published;

  @Schema(description = "Last active date of the assignment.", readOnly = true)
  private final @NotNull Instant lastActiveAt;

  @Schema(description = "Creation date of the assignment.", readOnly = true)
  private final @NotNull Instant createdAt;

  private AssignmentDto(Builder builder) {
    taskId = builder.taskId;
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

  public @Nonnull String getTaskId() {
    return taskId;
  }

  public @Nonnull TeamDto getTeam() {
    return team;
  }

  public @Nonnull Set<SpaceMemberSummaryDto> getAdvisors() {
    return advisors;
  }

  public @Nonnull Byte getProgress() {
    return progress;
  }

  public @Nullable Instant getEndedAt() {
    return endedAt;
  }

  public @Nullable AssignmentScoreDto getScore() {
    return score;
  }

  public @Nonnull Boolean getPublished() {
    return published;
  }

  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String taskId;
    private TeamDto team;
    private Set<SpaceMemberSummaryDto> advisors = new HashSet<>();
    private Byte progress;
    private Instant endedAt;
    private AssignmentScoreDto score;
    private Boolean published;
    private Instant lastActiveAt;
    private Instant createdAt;

    private Builder() {}

    public Builder taskId(@Nonnull String taskId) {
      this.taskId = taskId;
      return this;
    }

    public Builder team(@Nonnull TeamDto team) {
      this.team = team;
      return this;
    }

    public Builder advisors(@Nonnull Set<SpaceMemberSummaryDto> advisors) {
      this.advisors = advisors;
      return this;
    }

    public Builder progress(@Nonnull Byte progress) {
      this.progress = progress;
      return this;
    }

    public Builder endedAt(@Nullable Instant endedAt) {
      this.endedAt = endedAt;
      return this;
    }

    public Builder score(@Nullable AssignmentScoreDto score) {
      this.score = score;
      return this;
    }

    public Builder published(@Nonnull Boolean published) {
      this.published = published;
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

    public AssignmentDto build() {
      return new AssignmentDto(this);
    }
  }
}
