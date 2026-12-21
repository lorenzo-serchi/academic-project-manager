/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskAssignmentRequestCreation",
    description =
        "Payload to create a task assignment request. Directed to the space organizer. Type "
            + "(case-sensitive) is: "
            + RequestTypeDto.TASK_ASSIGNMENT_KEY)
@JsonTypeName(RequestTypeDto.TASK_ASSIGNMENT_KEY)
public final class TaskAssignmentRequestCreationReq extends RequestCreationReq {

  @Schema(
      description = "Identifier of the team to which the task will be assigned.",
      required = true)
  @NotBlank(message = "{request.task_proposal.creation.team_id.blank}")
  private final String teamId;

  @Schema(description = "Identifier of the proposed task.", required = true)
  @NotBlank(message = "{request.task_proposal.creation.task_id.blank}")
  private final String taskId;

  @JsonCreator
  public TaskAssignmentRequestCreationReq(
      @Nonnull String message, @Nonnull String teamId, @Nonnull String taskId) {
    super(message);
    this.teamId = teamId;
    this.taskId = taskId;
  }

  public @Nonnull String teamId() {
    return Objects.requireNonNull(teamId);
  }

  public @Nonnull String taskId() {
    return Objects.requireNonNull(taskId);
  }
}
