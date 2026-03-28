/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Task", description = "A task in a space.")
@JsonDeserialize(builder = TaskDto.Builder.class)
public class TaskDto implements ApplicationDto {

  @Schema(description = "Identifier of the task.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of the space this task belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Name of the space this task belongs to.", readOnly = true)
  private final @NotNull String spaceName;

  @Schema(description = "Title of the task.")
  @NotBlank(message = "{task.dto.title.blank}")
  @Size(max = TaskTitle.MAX_TEXT_LENGTH, message = "{task.dto.title.too_long}")
  private final String title;

  @Schema(description = "Statement of the task.")
  @NotBlank(message = "{task.dto.statement.blank}")
  @Size(max = TaskStatement.MAX_TEXT_LENGTH, message = "{task.dto.statement.too_long}")
  private final String statement;

  @Schema(description = "Drafted status of the task.")
  @NotNull(message = "{task.dto.drafted_status.required}")
  private final Boolean drafted;

  @Schema(description = "Creation date the task.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Last modified date of the task.", readOnly = true)
  private final @NotNull Instant modifiedAt;

  @Schema(description = "Creator of the task.", readOnly = true)
  private final @NotNull SpaceMemberDto creator;

  @Schema(description = "Summary information of the assignment.")
  private final AssignmentSummaryDto assignment;

  @Schema(description = "Labels added to the task.")
  @NotNull(message = "{task.dto.labels.required}")
  private final Set<LabelSummaryDto> labels;

  @Schema(description = "Whether the user can request the task.", readOnly = true)
  private final @NotNull Boolean userCanRequest;

  private TaskDto(@Nonnull Builder builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
    title = builder.title;
    statement = builder.statement;
    drafted = builder.drafted;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    creator = builder.creator;
    assignment = builder.assignment;
    labels = Set.copyOf(builder.labels);
    userCanRequest = builder.userCanRequest;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  public @Nonnull String getSpaceName() {
    return spaceName;
  }

  public @Nonnull String getTitle() {
    return title;
  }

  public @Nonnull String getStatement() {
    return statement;
  }

  public @Nonnull Boolean getDrafted() {
    return drafted;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull SpaceMemberDto getCreator() {
    return creator;
  }

  public @Nullable AssignmentSummaryDto getAssignment() {
    return assignment;
  }

  public @Nonnull Set<LabelSummaryDto> getLabels() {
    return labels;
  }

  public @Nonnull Boolean getUserCanRequest() {
    return userCanRequest;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskDto taskDto)) return false;
    return Objects.equals(id, taskDto.id)
        && Objects.equals(spaceId, taskDto.spaceId)
        && Objects.equals(spaceName, taskDto.spaceName)
        && Objects.equals(title, taskDto.title)
        && Objects.equals(statement, taskDto.statement)
        && Objects.equals(drafted, taskDto.drafted)
        && Objects.equals(createdAt, taskDto.createdAt)
        && Objects.equals(modifiedAt, taskDto.modifiedAt)
        && Objects.equals(creator, taskDto.creator)
        && Objects.equals(assignment, taskDto.assignment)
        && Objects.equals(labels, taskDto.labels)
        && Objects.equals(userCanRequest, taskDto.userCanRequest);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        spaceId,
        spaceName,
        title,
        statement,
        drafted,
        createdAt,
        modifiedAt,
        creator,
        assignment,
        labels,
        userCanRequest);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String spaceId;
    private String spaceName;
    private String title;
    private String statement;
    private Boolean drafted;
    private Instant createdAt;
    private Instant modifiedAt;
    private SpaceMemberDto creator;
    private AssignmentSummaryDto assignment;
    private Set<LabelSummaryDto> labels = new HashSet<>();
    private Boolean userCanRequest;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder spaceName(@Nonnull String spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public Builder title(@Nonnull String title) {
      this.title = title;
      return this;
    }

    public Builder statement(@Nonnull String statement) {
      this.statement = statement;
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

    public Builder modifiedAt(@Nonnull Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder creator(@Nonnull SpaceMemberDto creator) {
      this.creator = creator;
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

    public Builder userCanRequest(@Nonnull Boolean userCanRequest) {
      this.userCanRequest = userCanRequest;
      return this;
    }

    public TaskDto build() {
      return new TaskDto(this);
    }
  }
}
