/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.UpdatePayloadDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "Update",
    description =
        "Represents a persistent notification about something noteworthy that occurred in the application.")
@JsonDeserialize(builder = UpdateDto.Builder.class)
public class UpdateDto implements ApplicationDto {

  public static final String ID_KEY = "id";
  public static final String SEEN_KEY = "seen";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String TYPE_KEY = "type";
  public static final String PAYLOAD_KEY = "payload";

  @Schema(description = "Identifier of the update.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Whether the update has been marked as seen.")
  @NotNull(message = "{update.dto.seen.required}")
  private final Boolean seen;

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

  @JsonProperty(ID_KEY)
  public @Nonnull String getId() {
    return id;
  }

  @JsonProperty(SEEN_KEY)
  public @Nonnull Boolean getSeen() {
    return seen;
  }

  @JsonProperty(CREATED_AT_KEY)
  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @JsonProperty(TYPE_KEY)
  public @Nonnull UpdateTypeDto getType() {
    return type;
  }

  @JsonProperty(PAYLOAD_KEY)
  public @Nonnull UpdatePayloadDto getPayload() {
    return payload;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UpdateDto updateDto)) return false;
    return Objects.equals(id, updateDto.id)
        && Objects.equals(seen, updateDto.seen)
        && Objects.equals(createdAt, updateDto.createdAt)
        && type == updateDto.type
        && Objects.equals(payload, updateDto.payload);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, seen, createdAt, type, payload);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private boolean seen;
    private Instant createdAt;
    private UpdateTypeDto type;
    private UpdatePayloadDto payload;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(SEEN_KEY)
    public Builder seen(@Nonnull Boolean seen) {
      this.seen = seen;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(TYPE_KEY)
    public Builder type(@Nonnull UpdateTypeDto type) {
      this.type = type;
      return this;
    }

    @JsonProperty(PAYLOAD_KEY)
    public Builder payload(@Nonnull UpdatePayloadDto payload) {
      this.payload = payload;
      return this;
    }

    public UpdateDto build() {
      return new UpdateDto(this);
    }
  }
}
