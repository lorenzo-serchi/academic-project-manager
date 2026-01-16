/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.out;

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
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Space", description = "Represents a space.")
@JsonDeserialize(builder = SpaceDto.Builder.class)
public class SpaceDto implements ApplicationDto {

  public static final String ID_KEY = "id";
  public static final String NAME_KEY = "name";
  public static final String DESCRIPTION_KEY = "description";
  public static final String LOCKED_KEY = "locked";
  public static final String DISCOVERABLE_KEY = "discoverable";
  public static final String ORGANIZER_KEY = "organizer";
  public static final String MEMBERS_COUNT_KEY = "membersCount";
  public static final String CREATED_AT_KEY = "createdAt";

  @Schema(description = "Identifier of the space.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Name of the space.")
  @NotBlank(message = "{space.dto.name.blank}")
  @Size(max = SpaceName.MAX_TEXT_LENGTH, message = "{space.dto.name.too_long}")
  private final String name;

  @Schema(description = "Description of the space.")
  @NotNull(message = "{space.dto.description.required}")
  @Size(max = SpaceDescription.MAX_TEXT_LENGTH, message = "{space.dto.description.too_long}")
  private final String description;

  @Schema(description = "Locked status of the space.")
  @NotNull(message = "{space.dto.locked.required}")
  private final Boolean locked;

  @Schema(description = "Discoverability status of the space.")
  @NotNull(message = "{space.dto.discoverable.required}")
  private final Boolean discoverable;

  @Schema(description = "Organizer of the space.", readOnly = true)
  private final UserSummaryDto organizer;

  @Schema(
      description = "Number of members in the space (including the organizer).",
      readOnly = true)
  private final long membersCount;

  @Schema(description = "Creation date of the space.", readOnly = true)
  private final @NotNull Instant createdAt;

  private SpaceDto(Builder builder) {
    id = builder.id;
    name = builder.name;
    description = builder.description;
    locked = builder.locked;
    discoverable = builder.discoverable;
    organizer = builder.organizer;
    membersCount = builder.membersCount;
    createdAt = builder.createdAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  @JsonProperty(ID_KEY)
  public @Nonnull String getId() {
    return id;
  }

  @JsonProperty(NAME_KEY)
  public @Nonnull String getName() {
    return name;
  }

  @JsonProperty(DESCRIPTION_KEY)
  public @Nonnull String getDescription() {
    return description;
  }

  @JsonProperty(LOCKED_KEY)
  public @Nonnull Boolean getLocked() {
    return locked;
  }

  @JsonProperty(DISCOVERABLE_KEY)
  public @Nonnull Boolean getDiscoverable() {
    return discoverable;
  }

  @JsonProperty(ORGANIZER_KEY)
  public @Nullable UserSummaryDto getOrganizer() {
    return organizer;
  }

  @JsonProperty(MEMBERS_COUNT_KEY)
  public long membersCount() {
    return membersCount;
  }

  @JsonProperty(CREATED_AT_KEY)
  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceDto spaceDto)) return false;
    return membersCount == spaceDto.membersCount
        && Objects.equals(id, spaceDto.id)
        && Objects.equals(name, spaceDto.name)
        && Objects.equals(description, spaceDto.description)
        && Objects.equals(locked, spaceDto.locked)
        && Objects.equals(discoverable, spaceDto.discoverable)
        && Objects.equals(organizer, spaceDto.organizer)
        && Objects.equals(createdAt, spaceDto.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, name, description, locked, discoverable, organizer, membersCount, createdAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String name;
    private String description;
    private Boolean locked;
    private Boolean discoverable;
    private UserSummaryDto organizer;
    private long membersCount;
    private Instant createdAt;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(NAME_KEY)
    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    @JsonProperty(DESCRIPTION_KEY)
    public Builder description(@Nonnull String description) {
      this.description = description;
      return this;
    }

    @JsonProperty(LOCKED_KEY)
    public Builder locked(@Nonnull Boolean locked) {
      this.locked = locked;
      return this;
    }

    @JsonProperty(DISCOVERABLE_KEY)
    public Builder discoverable(@Nonnull Boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    @JsonProperty(ORGANIZER_KEY)
    public Builder organizer(@Nullable UserSummaryDto organizer) {
      this.organizer = organizer;
      return this;
    }

    @JsonProperty(MEMBERS_COUNT_KEY)
    public Builder membersCount(long membersCount) {
      this.membersCount = membersCount;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public SpaceDto build() {
      return new SpaceDto(this);
    }
  }
}
