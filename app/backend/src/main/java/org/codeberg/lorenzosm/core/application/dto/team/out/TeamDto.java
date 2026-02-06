/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

// TODO: add an 'assignment' field
@Schema(name = "Team", description = "A team in a space.")
@JsonDeserialize(builder = TeamDto.Builder.class)
public class TeamDto implements ApplicationDto {

  public static final String ID_KEY = "id";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String MEMBERS_KEY = "members";
  public static final String MEMBERS_COUNT_KEY = "membersCount";
  public static final String VERIFIED_KEY = "verified";
  public static final String DISCOVERABLE_KEY = "discoverable";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String LAST_ACTIVE_AT_KEY = "lastActiveAt";

  @Schema(description = "Identifier of the team.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of the space that the team belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Members of the team.", readOnly = true)
  private final @NotNull Set<TeamMemberSummaryDto> members;

  @Schema(description = "Number of members of the team.", readOnly = true)
  private final @NotNull Integer membersCount;

  @Schema(description = "The verified status of the team.")
  @NotNull(message = "{team.dto.verified.required}")
  private final Boolean verified;

  @Schema(description = "The discoverability status of the team.")
  @NotNull(message = "{team.dto.discoverable.required}")
  private final Boolean discoverable;

  @Schema(description = "Creation date of the team.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Last date the team performed some activity.", readOnly = true)
  private final @NotNull Instant lastActiveAt;

  private TeamDto(Builder builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    members = builder.members;
    membersCount = builder.membersCount;
    verified = builder.verified;
    discoverable = builder.discoverable;
    createdAt = builder.createdAt;
    lastActiveAt = builder.lastActiveAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  @JsonProperty(ID_KEY)
  public @Nonnull String getId() {
    return id;
  }

  @JsonProperty(SPACE_ID_KEY)
  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  @JsonProperty(MEMBERS_KEY)
  public @Nonnull Set<TeamMemberSummaryDto> getMembers() {
    return members;
  }

  @JsonProperty(MEMBERS_COUNT_KEY)
  public @Nonnull Integer getMembersCount() {
    return membersCount;
  }

  @JsonProperty(VERIFIED_KEY)
  public @Nonnull Boolean getVerified() {
    return verified;
  }

  @JsonProperty(DISCOVERABLE_KEY)
  public @Nonnull Boolean getDiscoverable() {
    return discoverable;
  }

  @JsonProperty(CREATED_AT_KEY)
  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @JsonProperty(LAST_ACTIVE_AT_KEY)
  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamDto teamDto)) return false;
    return Objects.equals(id, teamDto.id)
        && Objects.equals(spaceId, teamDto.spaceId)
        && Objects.equals(members, teamDto.members)
        && Objects.equals(membersCount, teamDto.membersCount)
        && Objects.equals(verified, teamDto.verified)
        && Objects.equals(discoverable, teamDto.discoverable)
        && Objects.equals(createdAt, teamDto.createdAt)
        && Objects.equals(lastActiveAt, teamDto.lastActiveAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, spaceId, members, membersCount, verified, discoverable, createdAt, lastActiveAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String spaceId;
    private Set<TeamMemberSummaryDto> members = new HashSet<>();
    private Integer membersCount;
    private Boolean verified;
    private Boolean discoverable;
    private Instant createdAt;
    private Instant lastActiveAt;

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

    @JsonProperty(MEMBERS_KEY)
    public Builder members(@Nonnull Set<TeamMemberSummaryDto> members) {
      this.members = members;
      return this;
    }

    @JsonProperty(MEMBERS_COUNT_KEY)
    public Builder membersCount(@Nonnull Integer membersCount) {
      this.membersCount = membersCount;
      return this;
    }

    @JsonProperty(VERIFIED_KEY)
    public Builder verified(@Nonnull Boolean verified) {
      this.verified = verified;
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

    @JsonProperty(LAST_ACTIVE_AT_KEY)
    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    public TeamDto build() {
      return new TeamDto(this);
    }
  }
}
