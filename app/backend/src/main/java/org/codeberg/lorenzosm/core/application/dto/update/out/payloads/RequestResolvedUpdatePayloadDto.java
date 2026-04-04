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
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestStatusDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestResolvedUpdatePayload",
    description = "Contains information about the resolution of a request. Data may be stale.")
@JsonTypeName(RequestResolvedUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = RequestResolvedUpdatePayloadDto.Builder.class)
public final class RequestResolvedUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "request_resolved_payload";
  private final UserSummaryDto requester;
  private final String requestId;
  private final RequestStatusDto status;
  private final String spaceId;
  private final String spaceName;

  private RequestResolvedUpdatePayloadDto(Builder builder) {
    requester = builder.requester;
    requestId = builder.requestId;
    status = builder.status;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @NotNull UserSummaryDto getRequester() {
    return requester;
  }

  public @NotNull String getRequestId() {
    return requestId;
  }

  public @NotNull RequestStatusDto getStatus() {
    return status;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public @Nonnull String getSpaceName() {
    return spaceName;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof RequestResolvedUpdatePayloadDto that)) return false;
    return Objects.equals(requester, that.requester)
        && Objects.equals(requestId, that.requestId)
        && status == that.status
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(requester, requestId, status, spaceId, spaceName);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private UserSummaryDto requester;
    private String requestId;
    private RequestStatusDto status;
    private String spaceId;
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

    public Builder status(@Nonnull RequestStatusDto status) {
      this.status = status;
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

    public RequestResolvedUpdatePayloadDto build() {
      return new RequestResolvedUpdatePayloadDto(this);
    }
  }
}
