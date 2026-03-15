/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.out;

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
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TaskSummary", description = "Essential information of a task (read-only).")
@JsonDeserialize(builder = TaskSummaryDto.Builder.class)
public class TaskSummaryDto implements ApplicationDto {

  /** The maximum number of words for task statement summary headlines. */
  public static final int STATEMENT_SUMMARY_HEADLINE_MAX_WORDS = 50;

  /** The maximum number of characters for task statements. */
  public static final int STATEMENT_SUMMARY_CUTOFF = 500;

  @Schema(description = "Identifier of the task.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Title of the task.", readOnly = true)
  private final @NotNull String title;

  @Schema(
      description =
          "The first " + STATEMENT_SUMMARY_CUTOFF + " characters of the statement of the task.",
      readOnly = true)
  private final @NotNull String statementSummary;

  @Schema(description = "Drafted status of the task.", readOnly = true)
  private final @NotNull Boolean drafted;

  @Schema(description = "Creation date the task.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Assignment summary information of the task.", readOnly = true)
  private final AssignmentSummaryDto assignment;

  @Schema(description = "Identifier of the space the task belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Name of the space the task belongs to.", readOnly = true)
  private final @NotNull String spaceName;

  @Schema(description = "Labels added to the task.", readOnly = true)
  private final @NotNull Set<LabelSummaryDto> labels;

  private TaskSummaryDto(Builder builder) {
    id = builder.id;
    title = builder.title;
    statementSummary = builder.statementSummary;
    drafted = builder.drafted;
    createdAt = builder.createdAt;
    assignment = builder.assignment;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
    labels = builder.labels;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getTitle() {
    return title;
  }

  public @Nonnull String getStatementSummary() {
    return statementSummary;
  }

  public @Nonnull Boolean getDrafted() {
    return drafted;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable AssignmentSummaryDto getAssignment() {
    return assignment;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  public @Nonnull String getSpaceName() {
    return spaceName;
  }

  public @Nonnull Set<LabelSummaryDto> getLabels() {
    return labels;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskSummaryDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(title, that.title)
        && Objects.equals(statementSummary, that.statementSummary)
        && Objects.equals(drafted, that.drafted)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(assignment, that.assignment)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName)
        && Objects.equals(labels, that.labels);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, title, statementSummary, drafted, createdAt, assignment, spaceId, spaceName, labels);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String title;
    private String statementSummary;
    private Boolean drafted;
    private Instant createdAt;
    private AssignmentSummaryDto assignment;
    private String spaceId;
    private String spaceName;
    private Set<LabelSummaryDto> labels = new HashSet<>();

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder title(@Nonnull String title) {
      this.title = title;
      return this;
    }

    public Builder statementSummary(@Nonnull String statementSummary) {
      this.statementSummary = statementSummary;
      return this;
    }

    public Builder drafted(@Nonnull Boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder assignment(@Nullable AssignmentSummaryDto assignment) {
      this.assignment = assignment;
      return this;
    }

    public Builder spaceId(@Nullable String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder spaceName(@Nullable String spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public Builder labels(@Nonnull Set<LabelSummaryDto> labels) {
      this.labels = labels;
      return this;
    }

    public TaskSummaryDto build() {
      return new TaskSummaryDto(this);
    }
  }
}
