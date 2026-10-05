/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignmentProgressReview", description = "A progress review of an assignment.")
@JsonDeserialize(builder = AssignmentProgressReviewDto.Builder.class)
public class AssignmentProgressReviewDto implements ApplicationDto {

  public static final String ID_KEY = "id";
  public static final String MESSAGE_KEY = "message";
  public static final String UPDATED_PROGRESS_KEY = "updatedProgress";
  public static final String CREATED_AT_KEY = "createdAt";

  @Schema(description = "Identifier of the progress review.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Message of the progress review.", readOnly = true)
  @JsonProperty(MESSAGE_KEY)
  private final @NotNull String message;

  @Schema(description = "Assignment progress set with this review.", readOnly = true)
  @JsonProperty(UPDATED_PROGRESS_KEY)
  private final @NotNull Byte updatedProgress;

  @Schema(description = "Creation date of the progress review.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  private AssignmentProgressReviewDto(@Nonnull Builder builder) {
    id = builder.id;
    message = builder.message;
    updatedProgress = builder.updatedProgress;
    createdAt = builder.createdAt;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getMessage() {
    return message;
  }

  public byte getUpdatedProgress() {
    return updatedProgress;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String message;
    private Byte updatedProgress;
    private Instant createdAt;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(MESSAGE_KEY)
    public Builder message(@Nonnull String message) {
      this.message = message;
      return this;
    }

    @JsonProperty(UPDATED_PROGRESS_KEY)
    public Builder updatedProgress(@Nonnull Byte updatedProgress) {
      this.updatedProgress = updatedProgress;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public @Nonnull AssignmentProgressReviewDto build() {
      return new AssignmentProgressReviewDto(this);
    }
  }
}
