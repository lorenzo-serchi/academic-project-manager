/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamActionRequestedUpdatePayload",
    description =
        "Contains information about a request that involves a team. Data may be stale.")
@JsonTypeName(TeamActionRequestedUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = TeamActionRequestedUpdatePayloadDto.Builder.class)
public final class TeamActionRequestedUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "team_action_requested_payload";
  private final UserSummaryDto requester;
  private final String requestId;
  private final String spaceName;

  private TeamActionRequestedUpdatePayloadDto(Builder builder) {
    requester = builder.requester;
    requestId = builder.requestId;
    spaceName = builder.spaceName;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public String getRequestId() {
    return requestId;
  }

  public String getSpaceName() {
    return spaceName;
  }

  public UserSummaryDto getRequester() {
    return requester;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private UserSummaryDto requester;
    private String requestId;
    private String spaceName;

    private Builder() {}

    public Builder requester(UserSummaryDto requester) {
      this.requester = requester;
      return this;
    }

    public Builder requestId(String requestId) {
      this.requestId = requestId;
      return this;
    }

    public Builder spaceName(String spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public TeamActionRequestedUpdatePayloadDto build() {
      return new TeamActionRequestedUpdatePayloadDto(this);
    }
  }
}
