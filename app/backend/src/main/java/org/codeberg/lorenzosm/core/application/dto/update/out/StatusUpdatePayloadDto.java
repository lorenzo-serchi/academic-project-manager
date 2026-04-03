/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.application.dto.update.out.TaskActionRequestedUpdatePayloadDto.Builder;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "StatusUpdatePayload",
    description = "Contains information about how to locate the change. Data may be stale.")
@JsonTypeName(StatusUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = Builder.class)
public final class StatusUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "status_changed_payload";
  private final String targetId;
  private final UpdateTargetType targetType;

  private StatusUpdatePayloadDto(Builder builder) {
    targetId = builder.targetId;
    targetType = builder.targetType;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @NotNull String getTargetId() {
    return targetId;
  }

  public @NotNull UpdateTargetType getTargetType() {
    return targetType;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof StatusUpdatePayloadDto that)) return false;
    return Objects.equals(targetId, that.targetId) && targetType == that.targetType;
  }

  @Override
  public int hashCode() {
    return Objects.hash(targetId, targetType);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String targetId;
    private UpdateTargetType targetType;

    private Builder() {}

    public Builder targetId(@Nonnull String targetId) {
      this.targetId = targetId;
      return this;
    }

    public Builder targetType(@Nonnull UpdateTargetType targetType) {
      this.targetType = targetType;
      return this;
    }

    public StatusUpdatePayloadDto build() {
      return new StatusUpdatePayloadDto(this);
    }
  }
}
