/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "Update",
    description =
        "Represents a persistent notification about something noteworthy that occurred in the application.")
public class UpdateDto implements ApplicationDto {

  @Schema(description = "Identifier of the update.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Whether the update has been marked as seen.", readOnly = true)
  private final @NotNull Boolean seen;

  @Schema(description = "Date when the update occurred.", readOnly = true)
  private final @NotNull Instant createdAt;

  // FIXME: having the type separate from the payload puts unnecessary coupling on client to match
  // 'update type' with 'payload type'
  @Schema(description = "Type of the update.", readOnly = true)
  private final @NotNull UpdateTypeDto type;

  @Schema(
      description = "Contains information specific to the type of update. Data may be stale.",
      readOnly = true)
  private final @NotNull UpdatePayloadDto payload;

  private UpdateDto(@Nonnull Builder builder) {
    id = builder.id;
    seen = builder.seen;
    createdAt = builder.createdAt;
    type = builder.type;
    payload = builder.payload;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public boolean getSeen() {
    return seen;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull UpdateTypeDto getType() {
    return type;
  }

  public @Nonnull UpdatePayloadDto getPayload() {
    return payload;
  }

  public static final class Builder {

    private String id;
    private boolean seen;
    private Instant createdAt;
    private UpdateTypeDto type;
    private UpdatePayloadDto payload;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder seen(boolean seen) {
      this.seen = seen;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder type(@Nonnull UpdateTypeDto type) {
      this.type = type;
      return this;
    }

    public Builder payload(@Nonnull UpdatePayloadDto payload) {
      this.payload = payload;
      return this;
    }

    public UpdateDto build() {
      return new UpdateDto(this);
    }
  }
}
