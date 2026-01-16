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
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignmentSummary", description = "Essential information of a task assignment.")
@JsonDeserialize(builder = AssignmentSummaryDto.Builder.class)
public class AssignmentSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the assignment.", readOnly = true)
  private final @NotNull String id;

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

  private AssignmentSummaryDto(Builder builder) {
    id = builder.id;
    team = builder.team;
    progress = builder.progress;
    score = builder.score;
    published = builder.published;
    lastActiveAt = builder.lastActiveAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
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

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentSummaryDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(team, that.team)
        && Objects.equals(progress, that.progress)
        && Objects.equals(score, that.score)
        && Objects.equals(published, that.published)
        && Objects.equals(lastActiveAt, that.lastActiveAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, team, progress, score, published, lastActiveAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private TeamSummaryDto team;
    private Byte progress;
    private AssignmentScoreDto score;
    private Boolean published;
    private Instant lastActiveAt;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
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

    public AssignmentSummaryDto build() {
      return new AssignmentSummaryDto(this);
    }
  }
}
