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
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskActionRequestedUpdatePayload",
    description = "Contains information about a request that involves a task. Data may be stale.")
@JsonTypeName(TaskActionRequestedUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = TaskActionRequestedUpdatePayloadDto.Builder.class)
public final class TaskActionRequestedUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "task_action_requested_payload";
  private final UserSummaryDto requester;
  private final String requestId;
  private final String taskTitle;
  private final String spaceName;

  private TaskActionRequestedUpdatePayloadDto(Builder builder) {
    requester = builder.requester;
    requestId = builder.requestId;
    taskTitle = builder.taskTitle;
    spaceName = builder.spaceName;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public @NotNull UserSummaryDto getRequester() {
    return requester;
  }

  public @NotNull String getRequestId() {
    return requestId;
  }

  public @NotNull String getTaskTitle() {
    return taskTitle;
  }

  public @NotNull String getSpaceName() {
    return spaceName;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskActionRequestedUpdatePayloadDto that)) return false;
    return Objects.equals(requester, that.requester)
        && Objects.equals(requestId, that.requestId)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(spaceName, that.spaceName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(requester, requestId, taskTitle, spaceName);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private UserSummaryDto requester;
    private String requestId;
    private String taskTitle;
    private String spaceName;

    private Builder() {}

    public Builder requester(@Nonnull UserSummaryDto requester) {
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

    public Builder spaceName(@Nonnull String spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public TaskActionRequestedUpdatePayloadDto build() {
      return new TaskActionRequestedUpdatePayloadDto(this);
    }
  }
}
