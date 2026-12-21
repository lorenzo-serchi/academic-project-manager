/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceMember", description = "A member of a space.")
@JsonDeserialize(builder = SpaceMemberDto.Builder.class)
public class SpaceMemberDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String ROLE_KEY = "role";
  public static final String JOINED_AT_KEY = "joinedAt";
  public static final String STATUS_KEY = "status";
  public static final String LEFT_AT_KEY = "leftAt";
  public static final String ACTIVE_ADVISORIES_LIMIT_KEY = "activeAdvisoriesLimit";
  public static final String ACTIVE_ADVISORIES_COUNT_KEY = "activeAdvisoriesCount";
  // optional fields
  public static final String USER_KEY = "user";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String ABOUT_KEY = "about";

  @Schema(description = "Identifier of the space member.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Role of the space member.", readOnly = true)
  @JsonProperty(ROLE_KEY)
  private final @NotNull SpaceRoleDto role;

  @Schema(description = "Date when the space member first joined the space.", readOnly = true)
  @JsonProperty(JOINED_AT_KEY)
  private final @NotNull Instant joinedAt;

  @Schema(description = "Status of the space member.", readOnly = true)
  @JsonProperty(STATUS_KEY)
  private final @NotNull SpaceMemberStatusDto status;

  @Schema(
      description = "Date when the space member left the space.",
      required = true,
      nullable = true)
  @JsonProperty(LEFT_AT_KEY)
  private final Instant leftAt;

  @Schema(
      description = "Limit to the active advisories count for the advisor.",
      required = true,
      nullable = true)
  @JsonProperty(ACTIVE_ADVISORIES_LIMIT_KEY)
  @PositiveOrZero(message = "{space_member.dto.active_advisories_limit.positive_or_zero}")
  private final Integer activeAdvisoriesLimit;

  @Schema(
      description = "Active advisories count of the advisor.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(ACTIVE_ADVISORIES_COUNT_KEY)
  @PositiveOrZero(message = "{space_member.dto.active_advisories_count.positive_or_zero}")
  private final Integer activeAdvisoriesCount;

  // TODO [api] add 'Set<AssignmentDto> activeAdvisories' (optional field), with TaskDto optionally
  //  included in each AssignmentDto.

  // TODO [api] add teamMemberships (optional field), and teamMembershipsCount

  @Schema(
      description = "User information of the space member (optional field).",
      implementation = UserDto.class,
      readOnly = true)
  @JsonProperty(USER_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<UserDto> user;

  @Schema(
      description = "Identifier of the space that the space member belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceId;

  @Schema(
      description =
          "Information about the interests and prospects of the user within the context of a space (optional field).",
      implementation = String.class)
  @JsonProperty(ABOUT_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<String> about;

  @JsonIgnore private final SpaceMemberCapabilities<DomainCapability> domainCapabilities;

  private SpaceMemberDto(@Nonnull Builder builder) {
    id = builder.id;
    role = builder.role;
    joinedAt = builder.joinedAt;
    status = builder.status;
    leftAt = builder.leftAt;
    activeAdvisoriesLimit = builder.activeAdvisoriesLimit;
    activeAdvisoriesCount = builder.activeAdvisoriesCount;
    about = builder.about;
    user = builder.user;
    spaceId = builder.spaceId;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull SpaceRoleDto role() {
    return role;
  }

  public @Nonnull Instant joinedAt() {
    return joinedAt;
  }

  public @Nonnull SpaceMemberStatusDto status() {
    return status;
  }

  public @Nullable Instant leftAt() {
    return leftAt;
  }

  public @Nullable Integer activeAdvisoriesLimit() {
    return activeAdvisoriesLimit;
  }

  public @Nullable Integer activeAdvisoriesCount() {
    return activeAdvisoriesCount;
  }

  public @Nullable NonNullableOptionalField<UserDto> user() {
    return user;
  }

  public @Nullable NonNullableOptionalField<String> spaceId() {
    return spaceId;
  }

  public @Nullable NullableOptionalField<String> about() {
    return about;
  }

  public @Nullable SpaceMemberCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        role,
        joinedAt,
        status,
        leftAt,
        activeAdvisoriesLimit,
        activeAdvisoriesCount,
        user,
        spaceId,
        about,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceMemberDto that)) return false;
    return Objects.equals(id, that.id)
        && role == that.role
        && Objects.equals(joinedAt, that.joinedAt)
        && status == that.status
        && Objects.equals(leftAt, that.leftAt)
        && Objects.equals(activeAdvisoriesLimit, that.activeAdvisoriesLimit)
        && Objects.equals(activeAdvisoriesCount, that.activeAdvisoriesCount)
        && Objects.equals(user, that.user)
        && Objects.equals(spaceId, that.spaceId)
        && Objects.equals(about, that.about)
        && Objects.equals(domainCapabilities, that.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private SpaceRoleDto role;
    private Instant joinedAt;
    private SpaceMemberStatusDto status;
    private Instant leftAt;
    private Integer activeAdvisoriesLimit;
    private Integer activeAdvisoriesCount;
    private NonNullableOptionalField<UserDto> user;
    private NonNullableOptionalField<String> spaceId;
    private NullableOptionalField<String> about;
    private SpaceMemberCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(ROLE_KEY)
    public Builder role(@Nonnull SpaceRoleDto role) {
      this.role = role;
      return this;
    }

    @JsonProperty(JOINED_AT_KEY)
    public Builder joinedAt(@Nonnull Instant joinedAt) {
      this.joinedAt = joinedAt;
      return this;
    }

    @JsonProperty(STATUS_KEY)
    public Builder status(@Nonnull SpaceMemberStatusDto status) {
      this.status = status;
      return this;
    }

    @JsonProperty(LEFT_AT_KEY)
    public Builder leftAt(@Nullable Instant leftAt) {
      this.leftAt = leftAt;
      return this;
    }

    @JsonProperty(ACTIVE_ADVISORIES_LIMIT_KEY)
    public Builder activeAdvisoriesLimit(@Nullable Integer activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = activeAdvisoriesLimit;
      return this;
    }

    @JsonProperty(ACTIVE_ADVISORIES_COUNT_KEY)
    public Builder activeAdvisoriesCount(@Nullable Integer activeAdvisoriesCount) {
      this.activeAdvisoriesCount = activeAdvisoriesCount;
      return this;
    }

    @JsonProperty(USER_KEY)
    public Builder user(@Nonnull UserDto user) {
      this.user = OptionalField.of(user);
      return this;
    }

    @JsonProperty(SPACE_ID_KEY)
    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = OptionalField.of(spaceId);
      return this;
    }

    @JsonProperty(ABOUT_KEY)
    public Builder about(@Nullable String about) {
      this.about = OptionalField.ofNullable(about);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nullable SpaceMemberCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull SpaceMemberDto build() {
      return new SpaceMemberDto(this);
    }
  }
}
