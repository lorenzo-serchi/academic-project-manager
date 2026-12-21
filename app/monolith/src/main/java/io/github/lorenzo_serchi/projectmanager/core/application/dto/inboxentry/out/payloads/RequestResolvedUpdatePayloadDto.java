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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestStatusDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestResolvedUpdatePayload",
    description = "Contains information about the resolution of a request. Data may be stale.")
@JsonTypeName(RequestResolvedUpdatePayloadDto.TYPE)
public final class RequestResolvedUpdatePayloadDto implements UpdatePayloadDto {

  public static final String REQUESTER_KEY = "requester";
  public static final String REQUEST_ID_KEY = "requestId";
  public static final String STATUS_KEY = "status";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String SPACE_NAME_KEY = "spaceName";

  static final String TYPE = "request_resolved_payload";

  @Schema(description = "User information of the requester.", readOnly = true)
  @JsonProperty(REQUESTER_KEY)
  private final @NotNull UserDto requester;

  @Schema(description = "Identifier of the request.", readOnly = true)
  @JsonProperty(REQUEST_ID_KEY)
  private final @NotNull String requestId;

  @Schema(description = "Status of the request after it was resolved.", readOnly = true)
  @JsonProperty(STATUS_KEY)
  private final @NotNull RequestStatusDto status;

  @Schema(description = "Identifier of the space the request belongs to.", readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  @Schema(description = "Name of the space the request belongs to.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  private RequestResolvedUpdatePayloadDto(@Nonnull Builder builder) {
    requester = builder.requester;
    requestId = builder.requestId;
    status = builder.status;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UserDto requester() {
    return requester;
  }

  public @Nonnull String requestId() {
    return requestId;
  }

  public @Nonnull RequestStatusDto status() {
    return status;
  }

  @Override
  public @Nonnull String type() {
    return TYPE;
  }

  public @Nonnull String spaceName() {
    return spaceName;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  @Override
  public int hashCode() {
    return Objects.hash(requester, requestId, status, spaceId, spaceName);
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

  public static final class Builder {

    private UserDto requester;
    private String requestId;
    private RequestStatusDto status;
    private String spaceId;
    private String spaceName;

    private Builder() {}

    public Builder requester(@Nonnull UserDto requester) {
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

    public @Nonnull RequestResolvedUpdatePayloadDto build() {
      return new RequestResolvedUpdatePayloadDto(this);
    }
  }
}
