/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TeamMember", description = "A member of a team.")
@JsonDeserialize(builder = TeamMemberDto.Builder.class)
public class TeamMemberDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String USER_KEY = "user";
  public static final String LEADER_KEY = "leader";
  public static final String PUBLISHING_CONSENT_KEY = "publishingConsent";
  public static final String CREATED_AT_KEY = "createdAt";
  // optional fields
  public static final String TEAM_ID_KEY = "teamId";

  @Schema(description = "Identifier of the team member.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "User information of the team member.", readOnly = true)
  @JsonProperty(USER_KEY)
  private final @NotNull UserDto user;

  @Schema(description = "Whether the team member is the leader.", readOnly = true)
  @JsonProperty(LEADER_KEY)
  private final @NotNull Boolean leader;

  @Schema(description = "Whether the team member has given publishing consent.")
  @JsonProperty(PUBLISHING_CONSENT_KEY)
  @NotNull(message = "{team_member.dto.publishing_consent.required}")
  private final Boolean publishingConsent;

  @Schema(description = "Date on which the team member joined the team.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Identifier of the team that the team member belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(TEAM_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> teamId;

  @JsonIgnore private final TeamMemberCapabilities<DomainCapability> domainCapabilities;

  private TeamMemberDto(@Nonnull Builder builder) {
    id = builder.id;
    user = builder.user;
    leader = builder.leader;
    publishingConsent = builder.publishingConsent;
    createdAt = builder.createdAt;
    teamId = builder.teamId;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull UserDto user() {
    return user;
  }

  public @Nonnull Boolean leader() {
    return leader;
  }

  public @Nonnull Boolean publishingConsent() {
    return publishingConsent;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable NonNullableOptionalField<String> teamId() {
    return teamId;
  }

  public @Nullable TeamMemberCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, user, leader, publishingConsent, createdAt, teamId, domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamMemberDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(user, that.user)
        && Objects.equals(leader, that.leader)
        && Objects.equals(publishingConsent, that.publishingConsent)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(teamId, that.teamId)
        && Objects.equals(domainCapabilities, that.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private UserDto user;
    private Boolean leader;
    private Boolean publishingConsent;
    private Instant createdAt;
    private NonNullableOptionalField<String> teamId;
    private TeamMemberCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(USER_KEY)
    public Builder user(@Nonnull UserDto user) {
      this.user = user;
      return this;
    }

    @JsonProperty(LEADER_KEY)
    public Builder leader(@Nonnull Boolean leader) {
      this.leader = leader;
      return this;
    }

    @JsonProperty(PUBLISHING_CONSENT_KEY)
    public Builder publishingConsent(@Nonnull Boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(TEAM_ID_KEY)
    public Builder teamId(@Nonnull String teamId) {
      this.teamId = OptionalField.of(teamId);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nullable TeamMemberCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull TeamMemberDto build() {
      return new TeamMemberDto(this);
    }
  }
}
