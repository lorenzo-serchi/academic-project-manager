/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TaskSummary", description = "Essential information of a task (read-only).")
@JsonDeserialize(builder = TaskSummaryDto.Builder.class)
public class TaskSummaryDto implements ApplicationDto {

  /** The cutoff length for statements. */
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
  private final @NotNull AssignmentSummaryDto assignment;

  @Schema(description = "Labels added to the task.", readOnly = true)
  private final @NotNull Set<LabelSummaryDto> labels;

  private TaskSummaryDto(Builder builder) {
    id = builder.id;
    title = builder.title;
    statementSummary = builder.statementSummary;
    drafted = builder.drafted;
    createdAt = builder.createdAt;
    assignment = builder.assignment;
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

  public @Nonnull AssignmentSummaryDto getAssignment() {
    return assignment;
  }

  public @Nonnull Set<LabelSummaryDto> getLabels() {
    return labels;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String title;
    private String statementSummary;
    private Boolean drafted;
    private Instant createdAt;
    private AssignmentSummaryDto assignment;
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

    public Builder labels(@Nonnull Set<LabelSummaryDto> labels) {
      this.labels = labels;
      return this;
    }

    public TaskSummaryDto build() {
      return new TaskSummaryDto(this);
    }
  }
}
