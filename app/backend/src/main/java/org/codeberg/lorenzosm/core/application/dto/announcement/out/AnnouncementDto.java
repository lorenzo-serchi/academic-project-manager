/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.announcement.out;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Announcement", description = "An announcement in a space.")
public class AnnouncementDto implements ApplicationDto {

  @Schema(description = "Identifier of the announcement.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of space the announcement belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Title of the announcement.")
  @NotBlank(message = "{announcement.dto.title.blank}")
  @Size(max = AnnouncementTitle.MAX_TEXT_LENGTH, message = "{announcement.dto.title.too_long}")
  private final String title;

  @Schema(description = "Message of the announcement.")
  @NotBlank(message = "{announcement.dto.message.blank}")
  @Size(max = AnnouncementMessage.MAX_TEXT_LENGTH, message = "{announcement.dto.message.too_long}")
  private final String message;

  @Schema(description = "Creation date of the announcement.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Last modified date of the announcement.", readOnly = true)
  private final @NotNull Instant modifiedAt;

  private AnnouncementDto(Builder builder) {
    id = Objects.requireNonNull(builder.id);
    spaceId = Objects.requireNonNull(builder.spaceId);
    title = Objects.requireNonNull(builder.title);
    message = Objects.requireNonNull(builder.message);
    createdAt = Objects.requireNonNull(builder.createdAt);
    modifiedAt = Objects.requireNonNull(builder.modifiedAt);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  public @Nonnull String getTitle() {
    return title;
  }

  public @Nonnull String getMessage() {
    return message;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AnnouncementDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(title, that.title)
        && Objects.equals(message, that.message)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(modifiedAt, that.modifiedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, spaceId, title, message, createdAt, modifiedAt);
  }

  public static final class Builder {

    private String id;
    private String spaceId;
    private String title;
    private String message;
    private Instant createdAt;
    private Instant modifiedAt;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder title(@Nonnull String title) {
      this.title = title;
      return this;
    }

    public Builder message(@Nullable String message) {
      this.message = message;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nonnull Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public AnnouncementDto build() {
      return new AnnouncementDto(this);
    }
  }
}
