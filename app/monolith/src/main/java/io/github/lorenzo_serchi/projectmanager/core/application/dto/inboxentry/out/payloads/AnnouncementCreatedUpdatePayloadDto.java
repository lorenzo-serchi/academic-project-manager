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
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementCreatedUpdatePayload",
    description = "Contains information about a new announcement in a space. Data may be stale.")
@JsonTypeName(AnnouncementCreatedUpdatePayloadDto.TYPE)
public final class AnnouncementCreatedUpdatePayloadDto implements UpdatePayloadDto {

  public static final String ANNOUNCEMENT_TITLE_KEY = "announcementTitle";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String SPACE_ID_KEY = "spaceId";

  static final String TYPE = "announcement_created_payload";

  @Schema(description = "Title of the created announcement.", readOnly = true)
  @JsonProperty(ANNOUNCEMENT_TITLE_KEY)
  private final @NotNull String announcementTitle;

  @Schema(description = "Name of the space the announcement is created in.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  @Schema(description = "Identifier of the space the announcement is created in.", readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  private AnnouncementCreatedUpdatePayloadDto(@Nonnull Builder builder) {
    announcementTitle = builder.announcementTitle;
    spaceName = builder.spaceName;
    spaceId = builder.spaceId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String announcementTitle() {
    return announcementTitle;
  }

  public @Nonnull String spaceName() {
    return spaceName;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  @Override
  public @Nonnull String type() {
    return TYPE;
  }

  @Override
  public int hashCode() {
    return Objects.hash(announcementTitle, spaceName, spaceId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AnnouncementCreatedUpdatePayloadDto that)) return false;
    return Objects.equals(announcementTitle, that.announcementTitle)
        && Objects.equals(spaceName, that.spaceName)
        && Objects.equals(spaceId, that.spaceId);
  }

  public static final class Builder {

    private String announcementTitle;
    private String spaceName;
    private String spaceId;

    private Builder() {}

    public Builder announcementTitle(@Nonnull String announcementTitle) {
      this.announcementTitle = announcementTitle;
      return this;
    }

    public Builder spaceName(@Nonnull String spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public @Nonnull AnnouncementCreatedUpdatePayloadDto build() {
      return new AnnouncementCreatedUpdatePayloadDto(this);
    }
  }
}
