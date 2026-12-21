/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "Request",
    description = "Represents a request in a space.",
    discriminatorProperty = RequestDto.DISCRIMINATOR_KEY,
    discriminatorMapping = {
      @DiscriminatorMapping(
          value = RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY,
          schema = AssignmentProgressReviewRequestDto.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TEAM_JOIN_KEY,
          schema = TeamJoinRequestDto.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TASK_ASSIGNMENT_KEY,
          schema = TaskAssignmentRequestDto.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TEAM_VERIFICATION_KEY,
          schema = TeamVerificationRequestDto.class),
    },
    oneOf = {
      AssignmentProgressReviewRequestDto.class,
      TeamJoinRequestDto.class,
      TaskAssignmentRequestDto.class,
      TeamVerificationRequestDto.class
    })
public abstract sealed class RequestDto implements ApplicationDto
    permits AssignmentProgressReviewRequestDto,
        TeamJoinRequestDto,
        TaskAssignmentRequestDto,
        TeamVerificationRequestDto {

  public static final String ID_KEY = "id";
  public static final String DISCRIMINATOR_KEY = "type";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String STATUS_KEY = "status";
  public static final String MESSAGE_KEY = "message";
  public static final String REQUESTER_KEY = "requester";
  public static final String CREATED_AT_KEY = "createdAt";

  @Schema(description = "Identifier of the request.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Type of the request.", readOnly = true)
  @JsonProperty(DISCRIMINATOR_KEY)
  private final @NotNull RequestTypeDto type;

  @Schema(description = "Identifier of the space the request belongs to.", readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  @Schema(description = "Name of the space the request belongs to.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  @Schema(description = "Status of the request.", readOnly = true)
  @JsonProperty(STATUS_KEY)
  private final @NotNull RequestStatusDto status;

  @Schema(description = "Message by the requester.", readOnly = true)
  @JsonProperty(MESSAGE_KEY)
  private final @NotNull String message;

  @Schema(description = "User information of the requester.", readOnly = true)
  @JsonProperty(REQUESTER_KEY)
  private final @NotNull UserDto requester;

  @Schema(description = "Creation date of the request", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @JsonIgnore private final RequestCapabilities<DomainCapability> domainCapabilities;

  protected <B extends Builder<B>> RequestDto(@Nonnull Builder<B> builder) {
    id = builder.id;
    type = builder.type;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
    status = builder.status;
    message = builder.message;
    requester = builder.requester;
    createdAt = builder.createdAt;
    domainCapabilities = builder.domainCapabilities;
  }

  public @NotNull RequestTypeDto type() {
    return type;
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  public @Nonnull String spaceName() {
    return spaceName;
  }

  public @Nonnull RequestStatusDto status() {
    return status;
  }

  public @Nonnull String message() {
    return message;
  }

  public @Nonnull UserDto requester() {
    return requester;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable RequestCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, type, spaceId, spaceName, status, message, requester, createdAt, domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof RequestDto that)) return false;
    return Objects.equals(id, that.id)
        && type == that.type
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(spaceName, that.spaceName)
        && status == that.status
        && Objects.equals(message, that.message)
        && Objects.equals(requester, that.requester)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(domainCapabilities, that.domainCapabilities);
  }

  public abstract static class Builder<B extends Builder<B>> {

    private final RequestTypeDto type;
    private String id;
    private String spaceId;
    private String spaceName;
    private RequestStatusDto status;
    private String message;
    private UserDto requester;
    private Instant createdAt;
    private RequestCapabilities<DomainCapability> domainCapabilities;

    protected Builder(@Nonnull RequestTypeDto type) {
      this.type = type;
    }

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    @JsonProperty(ID_KEY)
    public B id(@Nonnull String id) {
      this.id = id;
      return self();
    }

    @JsonProperty(SPACE_ID_KEY)
    public B spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return self();
    }

    @JsonProperty(SPACE_NAME_KEY)
    public B spaceName(@Nonnull String spaceName) {
      this.spaceName = spaceName;
      return self();
    }

    @JsonProperty(STATUS_KEY)
    public B status(@Nonnull RequestStatusDto status) {
      this.status = status;
      return self();
    }

    @JsonProperty(MESSAGE_KEY)
    public B message(@Nonnull String message) {
      this.message = message;
      return self();
    }

    @JsonProperty(REQUESTER_KEY)
    public B requester(@Nonnull UserDto requester) {
      this.requester = requester;
      return self();
    }

    @JsonProperty(CREATED_AT_KEY)
    public B createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return self();
    }

    @JsonIgnore
    public B domainCapabilities(
        @Nullable RequestCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return self();
    }

    public abstract @Nonnull RequestDto build();
  }
}
