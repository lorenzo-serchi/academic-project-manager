/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

// TODO: validation
@Schema(name = "Team", description = "A team in a space.")
@JsonDeserialize(builder = TeamDto.Builder.class)
public class TeamDto implements ApplicationDto {

  @Schema(description = "Identifier of the team.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of the space that the team belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Members of the team.", readOnly = true)
  private final @NotNull Set<TeamMemberDto> members;

  @Schema(description = "Number of members of the team.", readOnly = true)
  private final @NotNull Integer membersCount;

  @Schema(description = "The verified status of the team.", readOnly = true)
  private final @NotNull Boolean verified;

  @Schema(description = "The discoverability status of the team.")
  private final @NotNull Boolean discoverable;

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

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  public @Nonnull Set<TeamMemberDto> getMembers() {
    return members;
  }

  public @Nonnull Integer getMembersCount() {
    return membersCount;
  }

  public @Nonnull Boolean getVerified() {
    return verified;
  }

  public @Nonnull Boolean getDiscoverable() {
    return discoverable;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String spaceId;
    private Set<TeamMemberDto> members = new HashSet<>();
    private Integer membersCount;
    private Boolean verified;
    private Boolean discoverable;
    private Instant createdAt;
    private Instant lastActiveAt;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder members(@Nonnull Set<TeamMemberDto> members) {
      this.members = members;
      return this;
    }

    public Builder membersCount(@Nonnull Integer membersCount) {
      this.membersCount = membersCount;
      return this;
    }

    public Builder verified(@Nonnull Boolean verified) {
      this.verified = verified;
      return this;
    }

    public Builder discoverable(@Nonnull Boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    public TeamDto build() {
      return new TeamDto(this);
    }
  }
}
