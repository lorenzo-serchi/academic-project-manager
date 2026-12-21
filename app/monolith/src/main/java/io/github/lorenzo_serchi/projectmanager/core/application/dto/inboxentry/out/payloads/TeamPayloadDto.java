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
    name = "StatusUpdatePayload",
    description = "Contains information about how to locate a team. Data may be stale.")
@JsonTypeName(TeamPayloadDto.TYPE)
public final class TeamPayloadDto implements UpdatePayloadDto {

  public static final String TEAM_ID_KEY = "teamId";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String SPACE_NAME_KEY = "spaceName";

  static final String TYPE = "team_payload";

  @Schema(description = "Identifier of the target team.", readOnly = true)
  @JsonProperty(TEAM_ID_KEY)
  private final @NotNull String teamId;

  @Schema(
      description = "Identifier of the space which the target team belongs to.",
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  @Schema(description = "Name of the space which the target team belongs to.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  private TeamPayloadDto(@Nonnull Builder builder) {
    teamId = builder.teamId;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String teamId() {
    return teamId;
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
    return Objects.hash(teamId, spaceId, spaceName);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamPayloadDto that)) return false;
    return Objects.equals(teamId, that.teamId)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName);
  }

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

    public @Nonnull TeamPayloadDto build() {
      return new TeamPayloadDto(this);
    }
  }
}
