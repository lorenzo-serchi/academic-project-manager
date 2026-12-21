/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Space", description = "Represents a space.")
@JsonDeserialize(builder = SpaceDto.Builder.class)
public class SpaceDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String DESCRIPTION_KEY = "description";
  public static final String DISCOVERABLE_KEY = "discoverable";
  public static final String LOCKED_KEY = "locked";
  public static final String NAME_KEY = "name";
  // optional fields
  public static final String MEMBERSHIP_KEY = "membership";
  public static final String ORGANIZER_KEY = "organizer";
  public static final String STATISTICS_KEY = "statistics";
  public static final String PREFERENCES_KEY = "preferences";

  @Schema(description = "Identifier of the space.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Name of the space.")
  @JsonProperty(NAME_KEY)
  @NotBlank(message = "{space.dto.name.blank}")
  @Size(max = SpaceName.MAX_LENGTH, message = "{space.dto.name.too_long}")
  private final String name;

  @Schema(description = "Description of the space.")
  @JsonProperty(DESCRIPTION_KEY)
  @NotNull(message = "{space.dto.description.required}")
  @Size(max = SpaceDescription.MAX_LENGTH, message = "{space.dto.description.too_long}")
  private final String description;

  @Schema(description = "Locked status of the space.")
  @JsonProperty(LOCKED_KEY)
  @NotNull(message = "{space.dto.locked.required}")
  private final Boolean locked;

  @Schema(description = "Discoverability status of the space.")
  @JsonProperty(DISCOVERABLE_KEY)
  @NotNull(message = "{space.dto.discoverable.required}")
  private final Boolean discoverable;

  @Schema(description = "Creation date of the space.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description =
          "Membership information of the user with respect to the space. (optional field)",
      nullable = true,
      implementation = SpaceMemberDto.class,
      readOnly = true)
  @JsonProperty(MEMBERSHIP_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<SpaceMemberDto> membership;

  @Schema(
      description = "Organizer of the space (optional field).",
      implementation = UserDto.class,
      readOnly = true)
  @JsonProperty(ORGANIZER_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid UserDto> organizer;

  @Schema(
      description = "Statistics of the space (optional field).",
      implementation = SpaceStatisticsDto.class,
      readOnly = true)
  @JsonProperty(STATISTICS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid SpaceStatisticsDto> statistics;

  // TODO [api] make this patchable
  @Schema(
      description = "Preferences of the space (optional field).",
      implementation = SpacePreferencesDto.class,
      readOnly = true)
  @JsonProperty(PREFERENCES_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid SpacePreferencesDto> preferences;

  @JsonIgnore private final SpaceCapabilities<DomainCapability> domainCapabilities;

  private SpaceDto(@Nonnull Builder builder) {
    id = builder.id;
    name = builder.name;
    description = builder.description;
    locked = builder.locked;
    discoverable = builder.discoverable;
    createdAt = builder.createdAt;
    membership = builder.membership;
    organizer = builder.organizer;
    statistics = builder.statistics;
    preferences = builder.preferences;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String name() {
    return name;
  }

  public @Nonnull String description() {
    return description;
  }

  public @Nonnull Boolean locked() {
    return locked;
  }

  public @Nonnull Boolean discoverable() {
    return discoverable;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable NullableOptionalField<SpaceMemberDto> membership() {
    return membership;
  }

  public @Nullable NonNullableOptionalField<UserDto> organizer() {
    return organizer;
  }

  public @Nullable NonNullableOptionalField<SpaceStatisticsDto> statistics() {
    return statistics;
  }

  public @Nullable NonNullableOptionalField<SpacePreferencesDto> preferences() {
    return preferences;
  }

  public @Nullable SpaceCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        name,
        description,
        locked,
        discoverable,
        createdAt,
        membership,
        organizer,
        statistics,
        preferences,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceDto spaceDto)) return false;
    return Objects.equals(id, spaceDto.id)
        && Objects.equals(name, spaceDto.name)
        && Objects.equals(description, spaceDto.description)
        && Objects.equals(locked, spaceDto.locked)
        && Objects.equals(discoverable, spaceDto.discoverable)
        && Objects.equals(createdAt, spaceDto.createdAt)
        && Objects.equals(membership, spaceDto.membership)
        && Objects.equals(organizer, spaceDto.organizer)
        && Objects.equals(statistics, spaceDto.statistics)
        && Objects.equals(preferences, spaceDto.preferences)
        && Objects.equals(domainCapabilities, spaceDto.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String name;
    private String description;
    private Boolean locked;
    private Boolean discoverable;
    private Instant createdAt;
    private NullableOptionalField<SpaceMemberDto> membership;
    private NonNullableOptionalField<UserDto> organizer;
    private NonNullableOptionalField<SpaceStatisticsDto> statistics;
    private NonNullableOptionalField<SpacePreferencesDto> preferences;
    private SpaceCapabilities<DomainCapability> domainCapabilities;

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

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(MEMBERSHIP_KEY)
    public Builder membership(@Nullable SpaceMemberDto membership) {
      this.membership = OptionalField.ofNullable(membership);
      return this;
    }

    @JsonProperty(ORGANIZER_KEY)
    public Builder organizer(@Nonnull UserDto organizer) {
      this.organizer = OptionalField.of(organizer);
      return this;
    }

    @JsonProperty(STATISTICS_KEY)
    public Builder statistics(@Nonnull SpaceStatisticsDto statistics) {
      this.statistics = OptionalField.of(statistics);
      return this;
    }

    @JsonSetter(value = PREFERENCES_KEY, nulls = Nulls.FAIL)
    public Builder preferences(@Nonnull SpacePreferencesDto preferences) {
      this.preferences = OptionalField.of(preferences);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(@Nullable SpaceCapabilities<DomainCapability> capabilities) {
      this.domainCapabilities = capabilities;
      return this;
    }

    public @Nonnull SpaceDto build() {
      return new SpaceDto(this);
    }
  }
}
