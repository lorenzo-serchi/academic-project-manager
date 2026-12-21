/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.payloads;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentCreatedUpdatePayload",
    description = "Contains information about a new assignment. Data may be stale.")
@JsonTypeName(AssignmentCreatedUpdatePayloadDto.TYPE)
public final class AssignmentCreatedUpdatePayloadDto implements UpdatePayloadDto {

  public static final String TASK_TITLE_KEY = "taskTitle";
  public static final String ASSIGNMENT_ID_KEY = "assignmentId";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String SPACE_NAME_KEY = "spaceName";

  static final String TYPE = "assignment_created_payload";

  @Schema(description = "Title of the task of the created assignment.", readOnly = true)
  @JsonProperty(TASK_TITLE_KEY)
  private final @NotNull String taskTitle;

  @Schema(description = "Identifier of the created assignment.", readOnly = true)
  @JsonProperty(ASSIGNMENT_ID_KEY)
  private final @NotNull String assignmentId;

  @Schema(description = "Identifier of the space the assignment is created in.", readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  @Schema(description = "Name of the space the assignment is created in.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  private AssignmentCreatedUpdatePayloadDto(@Nonnull Builder builder) {
    taskTitle = builder.taskTitle;
    assignmentId = builder.assignmentId;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String taskTitle() {
    return taskTitle;
  }

  public @Nonnull String assignmentId() {
    return assignmentId;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  public @Nonnull String spaceName() {
    return spaceName;
  }

  @Override
  public @Nonnull String type() {
    return TYPE;
  }

  @Override
  public int hashCode() {
    return Objects.hash(taskTitle, assignmentId, spaceId, spaceName);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentCreatedUpdatePayloadDto that)) return false;
    return Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(assignmentId, that.assignmentId)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName);
  }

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

    public @Nonnull AssignmentCreatedUpdatePayloadDto build() {
      return new AssignmentCreatedUpdatePayloadDto(this);
    }
  }
}
