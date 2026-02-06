/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.core.application.dto.update.out.TeamAssignedUpdatePayloadDto.Builder;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamAssignedUpdatePayload",
    description = "Contains information about a team being assigned to a task. Data may be stale.")
@JsonTypeName(TeamAssignedUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = Builder.class)
public final class TeamAssignedUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "team_assigned_payload";
  private final String teamId;
  private final String taskTitle;
  private final String assignmentId;

  private TeamAssignedUpdatePayloadDto(Builder builder) {
    teamId = builder.teamId;
    taskTitle = builder.taskTitle;
    assignmentId = builder.assignmentId;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public String getTeamId() {
    return teamId;
  }

  public String getTaskTitle() {
    return taskTitle;
  }

  public String getAssignmentId() {
    return assignmentId;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public static final class Builder {

    private String teamId;
    private String taskTitle;
    private String assignmentId;

    private Builder() {}

    public Builder teamId(String teamId) {
      this.teamId = teamId;
      return this;
    }

    public Builder taskTitle(String taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    public Builder assignmentId(String assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public TeamAssignedUpdatePayloadDto build() {
      return new TeamAssignedUpdatePayloadDto(this);
    }
  }
}
