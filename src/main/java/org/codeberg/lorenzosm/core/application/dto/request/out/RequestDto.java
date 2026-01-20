/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "Request",
    description = "Represents a request in a space.",
    discriminatorProperty = RequestDto.DISCRIMINATOR_KEY,
    discriminatorMapping = {
      @DiscriminatorMapping(
          value = AssignmentProgressReviewRequestDto.TYPE,
          schema = AssignmentProgressReviewRequestDto.class),
      @DiscriminatorMapping(value = TeamJoinRequestDto.TYPE, schema = TeamJoinRequestDto.class),
      @DiscriminatorMapping(
          value = TaskAssignmentRequestDto.TYPE,
          schema = TaskAssignmentRequestDto.class),
      @DiscriminatorMapping(
          value = TeamVerificationRequestDto.TYPE,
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

  static final String DISCRIMINATOR_KEY = "type";

  @Schema(description = "Identifier of the request.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of the space the request belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Status of the request.", readOnly = true)
  private final @NotNull RequestStatusDto status;

  @Schema(description = "Message by the requester.", readOnly = true)
  private final @NotNull String message;

  @Schema(description = "Summary user information of the requester.", readOnly = true)
  private final @NotNull UserSummaryDto requester;

  @Schema(description = "Creation date of the request", readOnly = true)
  private final @NotNull Instant createdAt;

  protected <B extends Builder<B>> RequestDto(@Nonnull Builder<B> builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    status = builder.status;
    message = builder.message;
    requester = builder.requester;
    createdAt = builder.createdAt;
  }

  public abstract @Nonnull String getType();

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  public @Nonnull RequestStatusDto getStatus() {
    return status;
  }

  public @Nonnull String getMessage() {
    return message;
  }

  public @Nonnull UserSummaryDto getRequester() {
    return requester;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public abstract static class Builder<B extends Builder<B>> {

    private String id;
    private String spaceId;
    private RequestStatusDto status;
    private String message;
    private UserSummaryDto requester;
    private Instant createdAt;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B id(@Nonnull String id) {
      this.id = id;
      return self();
    }

    public B spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return self();
    }

    public B status(@Nonnull RequestStatusDto status) {
      this.status = status;
      return self();
    }

    public B message(@Nonnull String message) {
      this.message = message;
      return self();
    }

    public B requester(@Nonnull UserSummaryDto requester) {
      this.requester = requester;
      return self();
    }

    public B createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return self();
    }

    public abstract @Nonnull RequestDto build();
  }
}
