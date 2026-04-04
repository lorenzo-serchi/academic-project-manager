/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out.payloads;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentCreatedUpdatePayload",
    description = "Contains information about a new assignment. Data may be stale.")
@JsonTypeName(AssignmentCreatedPayloadDto.TYPE)
@JsonDeserialize(builder = AssignmentCreatedPayloadDto.Builder.class)
public final class AssignmentCreatedPayloadDto implements UpdatePayloadDto {

  static final String TYPE = "assignment_created_payload";
  private final String taskTitle;
  private final String assignmentId;
  private final String spaceId;
  private final String spaceName;

  private AssignmentCreatedPayloadDto(Builder builder) {
    taskTitle = builder.taskTitle;
    assignmentId = builder.assignmentId;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @NotNull String getTaskTitle() {
    return taskTitle;
  }

  public @NotNull String getAssignmentId() {
    return assignmentId;
  }

  public @NotNull String getSpaceId() {
    return spaceId;
  }

  public @NotNull String getSpaceName() {
    return spaceName;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentCreatedPayloadDto that)) return false;
    return Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(assignmentId, that.assignmentId)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(taskTitle, assignmentId, spaceId, spaceName);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String taskTitle;
    private String assignmentId;
    private String spaceId;
    private String spaceName;

    private Builder() {}

    public Builder taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    public Builder assignmentId(@Nonnull String assignmentId) {
      this.assignmentId = assignmentId;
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

    public AssignmentCreatedPayloadDto build() {
      return new AssignmentCreatedPayloadDto(this);
    }
  }
}
