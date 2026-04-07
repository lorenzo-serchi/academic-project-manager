/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.out;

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
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignmentSummary", description = "Essential information of a task assignment.")
@JsonDeserialize(builder = AssignmentSummaryDto.Builder.class)
public class AssignmentSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the assignment.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Title of the associated task.", readOnly = true)
  private final @NotNull String taskTitle;

  @Schema(description = "Summary information of the assigned team.", readOnly = true)
  private final @NotNull TeamSummaryDto team;

  @Schema(description = "Progress of the assignment.", readOnly = true)
  private final @NotNull Byte progress;

  @Schema(description = "Score given to the assignment.", readOnly = true)
  private final AssignmentScoreDto score;

  @Schema(description = "Published status of the assignment.", readOnly = true)
  private final @NotNull Boolean published;

  @Schema(description = "Last active date of the assignment.", readOnly = true)
  private final @NotNull Instant lastActiveAt;

  @Schema(description = "Labels added to the associated task.", readOnly = true)
  private final Set<LabelSummaryDto> labels;

  private AssignmentSummaryDto(Builder builder) {
    id = builder.id;
    taskTitle = builder.taskTitle;
    team = builder.team;
    progress = builder.progress;
    score = builder.score;
    published = builder.published;
    lastActiveAt = builder.lastActiveAt;
    labels = builder.labels;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getTaskTitle() {
    return taskTitle;
  }

  public @Nonnull TeamSummaryDto getTeam() {
    return team;
  }

  public @Nonnull Byte getProgress() {
    return progress;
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

  public @Nullable Set<LabelSummaryDto> getLabels() {
    return labels;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentSummaryDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(team, that.team)
        && Objects.equals(progress, that.progress)
        && Objects.equals(score, that.score)
        && Objects.equals(published, that.published)
        && Objects.equals(lastActiveAt, that.lastActiveAt)
        && Objects.equals(labels, that.labels);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, taskTitle, team, progress, score, published, lastActiveAt, labels);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String taskTitle;
    private TeamSummaryDto team;
    private Byte progress;
    private AssignmentScoreDto score;
    private Boolean published;
    private Instant lastActiveAt;
    private Set<LabelSummaryDto> labels = new HashSet<>();

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    public Builder team(@Nonnull TeamSummaryDto team) {
      this.team = team;
      return this;
    }

    public Builder progress(@Nonnull Byte progress) {
      this.progress = progress;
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

    public Builder labels(@Nullable Set<LabelSummaryDto> labels) {
      this.labels = labels;
      return this;
    }

    public AssignmentSummaryDto build() {
      return new AssignmentSummaryDto(this);
    }
  }
}
