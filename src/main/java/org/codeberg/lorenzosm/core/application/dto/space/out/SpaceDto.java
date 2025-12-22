/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Space", description = "Represents a space.")
@JsonDeserialize(builder = SpaceDto.Builder.class)
public class SpaceDto implements ApplicationDto {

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

  @Schema(description = "Number of members of the space, including the organizer.", readOnly = true)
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

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getName() {
    return name;
  }

  public @Nonnull String getDescription() {
    return description;
  }

  public @Nonnull Boolean getLocked() {
    return locked;
  }

  public @Nonnull Boolean getDiscoverable() {
    return discoverable;
  }

  public @Nullable UserSummaryDto getOrganizer() {
    return organizer;
  }

  public long membersCount(){
    return membersCount;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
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

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    public Builder description(@Nonnull String description) {
      this.description = description;
      return this;
    }

    public Builder locked(@Nonnull Boolean locked) {
      this.locked = locked;
      return this;
    }

    public Builder discoverable(@Nonnull Boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder organizer(@Nonnull UserSummaryDto organizer) {
      this.organizer = organizer;
      return this;
    }

    public Builder membersCount(long membersCount){
      this.membersCount = membersCount;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public SpaceDto build() {
      return new SpaceDto(this);
    }
  }
}
