/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMembersCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Team", description = "A team in a space.")
@JsonDeserialize(builder = TeamDto.Builder.class)
public class TeamDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String LEADER_KEY = "leader";
  public static final String MEMBERS_COUNT_KEY = "membersCount";
  public static final String STATUS_KEY = "status";
  public static final String VERIFIED_AT_KEY = "verifiedAt";
  public static final String DISCOVERABLE_KEY = "discoverable";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String LAST_ACTIVE_AT_KEY = "lastActiveAt";
  // optional fields
  public static final String PUBLISHING_CONSENT = "publishingConsent";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String MEMBERS_KEY = "members";
  public static final String ASSIGNMENT_KEY = "assignment";

  @Schema(description = "Identifier of the team.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "User information of the leader of the team.", readOnly = true)
  @JsonProperty(LEADER_KEY)
  private final @NotNull UserDto leader;

  @Schema(description = "Number of members of the team (inclusive of the leader).", readOnly = true)
  @JsonProperty(MEMBERS_COUNT_KEY)
  private final @NotNull Integer membersCount;

  @Schema(description = "The status of the team.")
  @NotNull(message = "{team.dto.status.required}")
  @JsonProperty(STATUS_KEY)
  private final TeamStatusDto status;

  @Schema(
      description = "Date when the team was verified.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(VERIFIED_AT_KEY)
  private final Instant verifiedAt;

  @Schema(description = "The discoverability status of the team.")
  @JsonProperty(DISCOVERABLE_KEY)
  @NotNull(message = "{team.dto.discoverable.required}")
  private final Boolean discoverable;

  @Schema(description = "Creation date of the team.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(description = "Last date the team was active.", readOnly = true)
  @JsonProperty(LAST_ACTIVE_AT_KEY)
  private final @NotNull Instant lastActiveAt;

  @Schema(
      description = "Whether all members have provided publishing consent (optional field).",
      implementation = Boolean.class,
      readOnly = true)
  @JsonProperty(PUBLISHING_CONSENT)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<Boolean> publishingConsent;

  @Schema(
      description = "Identifier of the space that the team belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceId;

  @Schema(
      description = "Name of the space that the team belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceName;

  @Schema(
      description = "Members of the team (optional field).",
      readOnly = true,
      implementation = TeamMembersCursoredPageDto.class)
  @JsonProperty(MEMBERS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid TeamMemberDto>> members;

  // TODO [api] add TaskDto as an optional field for the assignment ('ASSIGNMENT_TASK')
  @Schema(
      description = "The team's assignment (optional field).",
      implementation = AssignmentDto.class,
      readOnly = true)
  @JsonProperty(ASSIGNMENT_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<@Valid AssignmentDto> assignment;

  @JsonIgnore private final TeamCapabilities<DomainCapability> domainCapabilities;

  private TeamDto(@Nonnull Builder builder) {
    id = builder.id;
    leader = builder.leader;
    membersCount = builder.membersCount;
    status = builder.status;
    verifiedAt = builder.verifiedAt;
    discoverable = builder.discoverable;
    createdAt = builder.createdAt;
    lastActiveAt = builder.lastActiveAt;
    publishingConsent = builder.publishingConsent;
    spaceId = builder.spaceId;
    spaceName = builder.spaceName;
    members = builder.members;
    assignment = builder.assignment;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull UserDto leader() {
    return leader;
  }

  public @Nonnull Integer membersCount() {
    return membersCount;
  }

  public @Nonnull TeamStatusDto status() {
    return status;
  }

  public @Nullable Instant verifiedAt() {
    return verifiedAt;
  }

  public @Nonnull Boolean discoverable() {
    return discoverable;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nonnull Instant lastActiveAt() {
    return lastActiveAt;
  }

  public @Nullable NonNullableOptionalField<Boolean> publishingConsent() {
    return publishingConsent;
  }

  public @Nullable NonNullableOptionalField<String> spaceId() {
    return spaceId;
  }

  public @Nullable NonNullableOptionalField<String> spaceName() {
    return spaceName;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<TeamMemberDto>> members() {
    return members;
  }

  public @Nullable NullableOptionalField<AssignmentDto> assignment() {
    return assignment;
  }

  public @Nullable TeamCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        leader,
        membersCount,
        status,
        verifiedAt,
        discoverable,
        createdAt,
        lastActiveAt,
        publishingConsent,
        spaceId,
        spaceName,
        members,
        assignment,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamDto teamDto)) return false;
    return Objects.equals(id, teamDto.id)
        && Objects.equals(leader, teamDto.leader)
        && Objects.equals(membersCount, teamDto.membersCount)
        && Objects.equals(status, teamDto.status)
        && Objects.equals(verifiedAt, teamDto.verifiedAt)
        && Objects.equals(discoverable, teamDto.discoverable)
        && Objects.equals(createdAt, teamDto.createdAt)
        && Objects.equals(lastActiveAt, teamDto.lastActiveAt)
        && Objects.equals(publishingConsent, teamDto.publishingConsent)
        && Objects.equals(spaceId, teamDto.spaceId)
        && Objects.equals(spaceName, teamDto.spaceName)
        && Objects.equals(members, teamDto.members)
        && Objects.equals(assignment, teamDto.assignment)
        && Objects.equals(domainCapabilities, teamDto.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private UserDto leader;
    private Integer membersCount;
    private TeamStatusDto status;
    private Instant verifiedAt;
    private Boolean discoverable;
    private Instant createdAt;
    private Instant lastActiveAt;
    private NonNullableOptionalField<Boolean> publishingConsent;
    private NonNullableOptionalField<String> spaceId;
    private NonNullableOptionalField<String> spaceName;
    private NonNullableOptionalField<CursoredPageDto<TeamMemberDto>> members;
    private NullableOptionalField<AssignmentDto> assignment;
    private TeamCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(LEADER_KEY)
    public Builder leader(@Nonnull UserDto leader) {
      this.leader = leader;
      return this;
    }

    @JsonProperty(MEMBERS_COUNT_KEY)
    public Builder membersCount(@Nonnull Integer membersCount) {
      this.membersCount = membersCount;
      return this;
    }

    @JsonProperty(STATUS_KEY)
    public Builder status(@Nonnull TeamStatusDto status) {
      this.status = status;
      return this;
    }

    @JsonProperty(VERIFIED_AT_KEY)
    public Builder verifiedAt(@Nullable Instant verifiedAt) {
      this.verifiedAt = verifiedAt;
      return this;
    }

    @JsonProperty(DISCOVERABLE_KEY)
    public Builder discoverable(boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(LAST_ACTIVE_AT_KEY)
    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    @JsonProperty(PUBLISHING_CONSENT)
    public Builder publishingConsent(boolean publishingConsent) {
      this.publishingConsent = OptionalField.of(publishingConsent);
      return this;
    }

    @JsonProperty(SPACE_ID_KEY)
    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = OptionalField.of(spaceId);
      return this;
    }

    @JsonProperty(SPACE_NAME_KEY)
    public Builder spaceName(@Nonnull String spaceName) {
      this.spaceName = OptionalField.of(spaceName);
      return this;
    }

    @JsonProperty(MEMBERS_KEY)
    public Builder members(@Nonnull CursoredPageDto<TeamMemberDto> members) {
      this.members = OptionalField.of(members);
      return this;
    }

    @JsonProperty(ASSIGNMENT_KEY)
    public Builder assignment(@Nullable AssignmentDto assignment) {
      this.assignment = OptionalField.ofNullable(assignment);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nonnull TeamCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull TeamDto build() {
      return new TeamDto(this);
    }
  }
}
