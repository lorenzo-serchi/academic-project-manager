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
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.TaskActionRequestedUpdatePayloadDto.Builder;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "StatusUpdatePayload",
    description = "Contains information about how to locate the change. Data may be stale.")
@JsonTypeName(TeamStatusUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = Builder.class)
public final class TeamStatusUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "team_status_changed_payload";
  private final String teamId;
  private final String spaceId;
  private final String spaceName;

  private TeamStatusUpdatePayloadDto(Builder builder) {
    teamId = builder.teamId;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @NotNull String getTeamId() {
    return teamId;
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
    if (!(o instanceof TeamStatusUpdatePayloadDto that)) return false;
    return Objects.equals(teamId, that.teamId)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(teamId, spaceId, spaceName);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String teamId;
    private String spaceId;
    private String spaceName;

    private Builder() {}

    public Builder teamId(@Nonnull String teamId) {
      this.teamId = teamId;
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

    public TeamStatusUpdatePayloadDto build() {
      return new TeamStatusUpdatePayloadDto(this);
    }
  }
}
