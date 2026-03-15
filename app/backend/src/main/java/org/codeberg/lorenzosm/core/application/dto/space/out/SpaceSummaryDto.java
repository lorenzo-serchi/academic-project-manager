/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceSummaryDto.Builder;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceSummary", description = "Essential information of a space (read-only).")
@JsonDeserialize(builder = Builder.class)
public class SpaceSummaryDto implements ApplicationDto {

  /** The maximum number of words for space description summary headlines. */
  public static final int DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS = 50;

  /** The maximum number of characters for space descriptions. */
  public static final int DESCRIPTION_SUMMARY_CUTOFF = 250;

  @Schema(description = "Identifier of the space.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Name of the space.", readOnly = true)
  private final @NotNull String name;

  @Schema(
      description =
          "A summary of the description of the space. If a text search query was supplied, only "
              + "relevant parts are returned and highlighted, up to "
              + DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS
              + " words. Otherwise the first "
              + DESCRIPTION_SUMMARY_CUTOFF
              + " characters of the description are included.",
      readOnly = true)
  private final String descriptionSummary;

  @Schema(description = "Locked status of the space.", readOnly = true)
  private final @NotNull Boolean locked;

  @Schema(description = "Discoverability status of the space.", readOnly = true)
  private final @NotNull Boolean discoverable;

  @Schema(description = "Organizer of the space.", readOnly = true)
  private final @NotNull UserSummaryDto organizer;

  @Schema(
      description = "Number of members in the space (including the organizer).",
      readOnly = true)
  private final long membersCount;

  @Schema(description = "Creation date of the space.", readOnly = true)
  private final @NotNull Instant createdAt;

  private SpaceSummaryDto(Builder builder) {
    id = builder.id;
    name = builder.name;
    descriptionSummary = builder.descriptionSummary;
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

  public @Nonnull String getDescriptionSummary() {
    return descriptionSummary;
  }

  public @Nonnull Boolean getLocked() {
    return locked;
  }

  public @Nonnull Boolean getDiscoverable() {
    return discoverable;
  }

  public @Nonnull UserSummaryDto getOrganizer() {
    return organizer;
  }

  public long getMembersCount() {
    return membersCount;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceSummaryDto that)) return false;
    return membersCount == that.membersCount
        && Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(descriptionSummary, that.descriptionSummary)
        && Objects.equals(locked, that.locked)
        && Objects.equals(discoverable, that.discoverable)
        && Objects.equals(organizer, that.organizer)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, name, descriptionSummary, locked, discoverable, organizer, membersCount, createdAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String name;
    private String descriptionSummary;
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

    public Builder descriptionSummary(@Nonnull String descriptionSummary) {
      this.descriptionSummary = descriptionSummary;
      return this;
    }

    public Builder locked(boolean locked) {
      this.locked = locked;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder organizer(@Nonnull UserSummaryDto organizer) {
      this.organizer = organizer;
      return this;
    }

    public Builder membersCount(long membersCount) {
      this.membersCount = membersCount;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public SpaceSummaryDto build() {
      return new SpaceSummaryDto(this);
    }
  }
}
