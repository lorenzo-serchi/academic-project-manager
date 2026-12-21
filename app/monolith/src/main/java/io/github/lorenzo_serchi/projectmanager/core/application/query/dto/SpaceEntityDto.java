/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import static java.util.Collections.emptyMap;
import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpacePreferences;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;

public record SpaceEntityDto(
    // non-optional fields
    long id,
    @Nonnull SpaceIdExt spaceId,
    @Nonnull SpaceName name,
    @Nonnull String descriptionSummary,
    @Nonnull Boolean locked,
    @Nonnull Boolean discoverable,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable SpaceMemberEntityDto membership,
    @Nullable UserEntityDto organizer,
    @Nullable Map<SpaceStatisticType, Short> statistics,
    @Nullable SpacePreferences preferences)
    implements EntityDto {

  private SpaceEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.spaceId,
        builder.name,
        builder.descriptionSummary,
        builder.locked,
        builder.discoverable,
        builder.createdAt,
        builder.membership,
        builder.organizer,
        builder.statistics != null
            ? builder.statistics.stream()
                .collect(toMap(SpaceStatisticEntityDto::type, SpaceStatisticEntityDto::value))
            : emptyMap(),
        builder.preferences);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private SpaceIdExt spaceId;
    private SpaceName name;
    private String descriptionSummary;
    private Boolean locked;
    private Boolean discoverable;
    private Instant createdAt;
    private SpaceMemberEntityDto membership;
    private UserEntityDto organizer;
    private Set<SpaceStatisticEntityDto> statistics;
    private SpacePreferences preferences;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder name(@Nonnull SpaceName name) {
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

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder membership(@Nullable SpaceMemberEntityDto membership) {
      this.membership = membership;
      return this;
    }

    public Builder organizer(@Nullable UserEntityDto organizer) {
      this.organizer = organizer;
      return this;
    }

    public Builder statistics(@Nullable Set<SpaceStatisticEntityDto> statistics) {
      this.statistics = statistics;
      return this;
    }

    public Builder preferences(@Nullable SpacePreferences preferences) {
      this.preferences = preferences;
      return this;
    }

    public @Nonnull SpaceEntityDto build() {
      return new SpaceEntityDto(this);
    }
  }
}
