/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TaskCreation", description = "Payload to create a task.")
public record CreateTaskRequest(

    @Schema(description = "Identifier of the space the task is to be created in.", required = true)
    @NotBlank(message = "{task.create.space_id.blank}")
    @Nonnull String spaceId,

    @Schema(description = "Title of the task.", required = true)
    @NotBlank(message = "{task.create.title.blank}")
    @Size(max = TaskTitle.MAX_TEXT_LENGTH, message = "{task.create.title.too_long}")
    @Nonnull String title,

    @Schema(description = "Statement of the task.", defaultValue = "")
    @Size(max = TaskStatement.MAX_TEXT_LENGTH, message = "{task.create.statement.too_long}")
    @Nonnull String statement,

    @Schema(description = "Determines if the task is drafted.", defaultValue = "true")
    @Nonnull Boolean drafted,

    @Schema(description = "Set of identifiers of the labels to apply to the task.")
    @Nonnull Set<String> labelIds) {

  public CreateTaskRequest {
    if (drafted == null) {
      drafted = true;
    }
    if (statement == null) {
      statement = "";
    }
  }
}
