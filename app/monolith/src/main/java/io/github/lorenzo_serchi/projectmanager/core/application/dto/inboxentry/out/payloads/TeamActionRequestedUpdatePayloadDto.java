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
    name = "TeamActionRequestedUpdatePayload",
    description = "Contains information about a request that involves a team. Data may be stale.")
@JsonTypeName(TeamActionRequestedUpdatePayloadDto.TYPE)
public final class TeamActionRequestedUpdatePayloadDto implements UpdatePayloadDto {

  public static final String REQUESTER_KEY = "requester";
  public static final String REQUEST_ID_KEY = "requestId";
  public static final String TEAM_ID_KEY = "teamId";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String SPACE_ID_KEY = "spaceId";

  static final String TYPE = "team_action_requested_payload";

  @Schema(description = "User information of the requester.", readOnly = true)
  @JsonProperty(REQUESTER_KEY)
  private final @NotNull UserDto requester;

  @Schema(description = "Identifier of the request.", readOnly = true)
  @JsonProperty(REQUEST_ID_KEY)
  private final @NotNull String requestId;

  @Schema(description = "Identifier of the target team.", readOnly = true)
  @JsonProperty(TEAM_ID_KEY)
  private final @NotNull String teamId;

  @Schema(description = "Name of the space which the target team belongs to.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  @Schema(
      description = "Identifier of the space which the target team belongs to.",
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  private TeamActionRequestedUpdatePayloadDto(@Nonnull Builder builder) {
    requester = builder.requester;
    requestId = builder.requestId;
    teamId = builder.teamId;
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

  public @Nonnull String requestId() {
    return requestId;
  }

  public @Nonnull String teamId() {
    return teamId;
  }

  public @Nonnull String spaceName() {
    return spaceName;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  public @Nonnull UserDto requester() {
    return requester;
  }

  @Override
  public int hashCode() {
    return Objects.hash(requester, requestId, teamId, spaceName, spaceId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamActionRequestedUpdatePayloadDto that)) return false;
    return Objects.equals(requester, that.requester)
        && Objects.equals(requestId, that.requestId)
        && Objects.equals(teamId, that.teamId)
        && Objects.equals(spaceName, that.spaceName)
        && Objects.equals(spaceId, that.spaceId);
  }

  public static final class Builder {

    private UserDto requester;
    private String requestId;
    private String teamId;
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

    public Builder teamId(@Nonnull String teamId) {
      this.teamId = teamId;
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

    public @Nonnull TeamActionRequestedUpdatePayloadDto build() {
      return new TeamActionRequestedUpdatePayloadDto(this);
    }
  }
}
