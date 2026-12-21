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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskActionRequestedUpdatePayload",
    description = "Contains information about a request that involves a task. Data may be stale.")
@JsonTypeName(TaskActionRequestedUpdatePayloadDto.TYPE)
public final class TaskActionRequestedUpdatePayloadDto implements UpdatePayloadDto {

  public static final String REQUESTER_KEY = "requester";
  public static final String REQUEST_ID_KEY = "requestId";
  public static final String TASK_TITLE_KEY = "taskTitle";
  public static final String TASK_ID_KEY = "taskId";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String SPACE_ID_KEY = "spaceId";

  static final String TYPE = "task_action_requested_payload";

  @Schema(description = "User information of the requester.", readOnly = true)
  @JsonProperty(REQUESTER_KEY)
  private final @NotNull UserDto requester;

  @Schema(description = "Identifier of the request.", readOnly = true)
  @JsonProperty(REQUEST_ID_KEY)
  private final @NotNull String requestId;

  @Schema(description = "Title of the target task.", readOnly = true)
  @JsonProperty(TASK_TITLE_KEY)
  private final @NotNull String taskTitle;

  @Schema(description = "Identifier of the target task.", readOnly = true)
  @JsonProperty(TASK_ID_KEY)
  private final @NotNull String taskId;

  @Schema(description = "Name of the space which the target task belongs to.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  @Schema(
      description = "Identifier of the space which the target task belongs to.",
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  private TaskActionRequestedUpdatePayloadDto(@Nonnull Builder builder) {
    requester = builder.requester;
    requestId = builder.requestId;
    taskTitle = builder.taskTitle;
    taskId = builder.taskId;
    spaceName = builder.spaceName;
    spaceId = builder.spaceId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  @Override
  public @Nonnull String type() {
    return TYPE;
  }

  public @Nonnull UserDto requester() {
    return requester;
  }

  public @Nonnull String requestId() {
    return requestId;
  }

  public @Nonnull String taskTitle() {
    return taskTitle;
  }

  public @Nonnull String taskId() {
    return taskId;
  }

  public @Nonnull String spaceName() {
    return spaceName;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  @Override
  public int hashCode() {
    return Objects.hash(requester, requestId, taskTitle, taskId, spaceName, spaceId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskActionRequestedUpdatePayloadDto that)) return false;
    return Objects.equals(requester, that.requester)
        && Objects.equals(requestId, that.requestId)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(taskId, that.taskId)
        && Objects.equals(spaceName, that.spaceName)
        && Objects.equals(spaceId, that.spaceId);
  }

  public static final class Builder {

    private UserDto requester;
    private String requestId;
    private String taskTitle;
    private String taskId;
    private String spaceName;
    private String spaceId;

    private Builder() {}

    public Builder requester(@Nonnull UserDto requester) {
      this.requester = requester;
      return this;
    }

    public Builder requestId(@Nonnull String requestId) {
      this.requestId = requestId;
      return this;
    }

    public Builder taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    public Builder taskId(@Nonnull String taskId) {
      this.taskId = taskId;
      return this;
    }

    public Builder spaceName(@Nonnull String spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public @Nonnull TaskActionRequestedUpdatePayloadDto build() {
      return new TaskActionRequestedUpdatePayloadDto(this);
    }
  }
}
