/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Announcement", description = "An announcement in a space.")
@JsonDeserialize(builder = AnnouncementDto.Builder.class)
public class AnnouncementDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String TITLE_KEY = "title";
  public static final String MESSAGE_KEY = "message";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String MODIFIED_AT_KEY = "modifiedAt";

  @Schema(description = "Identifier of the announcement.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Identifier of space the announcement belongs to.", readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  @Schema(description = "Title of the announcement.")
  @JsonProperty(TITLE_KEY)
  @NotBlank(message = "{announcement.dto.title.blank}")
  @Size(max = AnnouncementTitle.MAX_LENGTH, message = "{announcement.dto.title.too_long}")
  private final String title;

  @Schema(description = "Message of the announcement.")
  @JsonProperty(MESSAGE_KEY)
  @NotBlank(message = "{announcement.dto.message.blank}")
  @Size(max = AnnouncementMessage.MAX_LENGTH, message = "{announcement.dto.message.too_long}")
  private final String message;

  @Schema(description = "Creation date of the announcement.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Last modification date of the announcement.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(MODIFIED_AT_KEY)
  private final Instant modifiedAt;

  // TODO [api] [feature] add seenAt, seenBy, seenByCount optional fields

  @JsonIgnore private final AnnouncementCapabilities<DomainCapability> domainCapabilities;

  private AnnouncementDto(@Nonnull Builder builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    title = builder.title;
    message = builder.message;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  public @Nonnull String title() {
    return title;
  }

  public @Nonnull String message() {
    return message;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable Instant modifiedAt() {
    return modifiedAt;
  }

  public @Nullable AnnouncementCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, spaceId, title, message, createdAt, modifiedAt, domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AnnouncementDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(title, that.title)
        && Objects.equals(message, that.message)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(modifiedAt, that.modifiedAt)
        && Objects.equals(domainCapabilities, that.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String spaceId;
    private String title;
    private String message;
    private Instant createdAt;
    private Instant modifiedAt;
    private AnnouncementCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(SPACE_ID_KEY)
    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    @JsonProperty(TITLE_KEY)
    public Builder title(@Nonnull String title) {
      this.title = title;
      return this;
    }

    @JsonProperty(MESSAGE_KEY)
    public Builder message(@Nullable String message) {
      this.message = message;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(MODIFIED_AT_KEY)
    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nonnull AnnouncementCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull AnnouncementDto build() {
      return new AnnouncementDto(this);
    }
  }
}
