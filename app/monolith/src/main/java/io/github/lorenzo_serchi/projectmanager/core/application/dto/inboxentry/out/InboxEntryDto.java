/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.payloads.UpdatePayloadDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "InboxEntry",
    description =
        "Represents an entry in a user's inbox for a persistent notification about something noteworthy that occurred in the application.")
public class InboxEntryDto implements ApplicationDto {

  public static final String ID_KEY = "id";
  public static final String SEEN_KEY = "seen";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String TYPE_KEY = "type";
  public static final String PAYLOAD_KEY = "payload";

  @Schema(description = "Identifier of the update this is an entry of.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Whether the entry has been marked as seen.")
  @JsonProperty(SEEN_KEY)
  @NotNull(message = "{update.dto.seen.required}")
  private final @NotNull Boolean seen;

  @Schema(description = "Date when the update occurred.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  // FIXME [api] having the type separate from the payload puts unnecessary coupling on client to
  //  match 'update type' with 'payload type'
  @Schema(description = "Type of the update.", readOnly = true)
  @JsonProperty(TYPE_KEY)
  private final @NotNull UpdateTypeDto type;

  @Schema(
      description = "Contains information specific to the type of update. Data may be stale.",
      readOnly = true)
  @JsonProperty(PAYLOAD_KEY)
  private final @NotNull UpdatePayloadDto payload;

  private InboxEntryDto(@Nonnull Builder builder) {
    id = builder.id;
    seen = builder.seen;
    createdAt = builder.createdAt;
    type = builder.type;
    payload = builder.payload;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull Boolean seen() {
    return seen;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nonnull UpdateTypeDto type() {
    return type;
  }

  public @Nonnull UpdatePayloadDto payload() {
    return payload;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, seen, createdAt, type, payload);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof InboxEntryDto inboxEntryDto)) return false;
    return Objects.equals(id, inboxEntryDto.id)
        && Objects.equals(seen, inboxEntryDto.seen)
        && Objects.equals(createdAt, inboxEntryDto.createdAt)
        && type == inboxEntryDto.type
        && Objects.equals(payload, inboxEntryDto.payload);
  }

  public static final class Builder {

    private String id;
    private Boolean seen;
    private Instant createdAt;
    private UpdateTypeDto type;
    private UpdatePayloadDto payload;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder seen(@Nonnull Boolean seen) {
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

    public @Nonnull InboxEntryDto build() {
      return new InboxEntryDto(this);
    }
  }
}
