/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import org.codeberg.lorenzosm.core.application.dto.request.out.TaskAssignmentRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonTypeName(TaskAssignmentRequestDto.TYPE)
@Schema(
    name = "TaskAssignmentRequestCreation",
    description =
        "Payload to create a task assignment request. Directed to the space organizer. Type "
            + "(case-sensitive) is: " + TaskAssignmentRequestDto.TYPE)
public final class CreateTaskAssignmentRequestReq extends CreateRequestReq {

  @Schema(
      description = "Identifier of the team to which the task will be assigned.",
      required = true)
  @NotBlank(message = "{request.task_proposal.create.team_id.blank}")
  private final String teamId;

  @Schema(description = "Identifier of the proposed task.", required = true)
  @NotBlank(message = "{request.task_proposal.create.task_id.blank}")
  private final String taskId;

  @JsonCreator
  public CreateTaskAssignmentRequestReq(
      @Nonnull String message,
      @Nonnull String teamId,
      @Nonnull String taskId) {
    super(message);
    this.teamId = teamId;
    this.taskId = taskId;
  }

  public @Nonnull String teamId() {
    return teamId;
  }

  public @Nonnull String taskId() {
    return taskId;
  }
}
