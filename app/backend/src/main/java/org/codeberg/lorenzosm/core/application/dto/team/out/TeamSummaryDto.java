/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TeamSummary", description = "Essential information of a team (read-only).")
@JsonDeserialize(builder = TeamSummaryDto.Builder.class)
public class TeamSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the team.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Summary user information of the leader of the team.", readOnly = true)
  private final UserSummaryDto leader;

  @Schema(description = "Number of members in the team.", readOnly = true)
  private final @NotNull Integer membersCount;

  @Schema(description = "The verified status of the team.", readOnly = true)
  private final @NotNull Boolean verified;

  @Schema(description = "The discoverability status of the team.", readOnly = true)
  private final @NotNull Boolean discoverable;

  @Schema(description = "Creation date of the team.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Last date the team performed some activity.", readOnly = true)
  private final @NotNull Instant lastActiveAt;

  private TeamSummaryDto(Builder builder) {
    id = builder.id;
    leader = builder.leader;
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

  public @Nullable UserSummaryDto getLeader() {
    return leader;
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

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamSummaryDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(leader, that.leader)
        && Objects.equals(membersCount, that.membersCount)
        && Objects.equals(verified, that.verified)
        && Objects.equals(discoverable, that.discoverable)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(lastActiveAt, that.lastActiveAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, leader, membersCount, verified, discoverable, createdAt, lastActiveAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private UserSummaryDto leader;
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

    public Builder leader(@Nullable UserSummaryDto leader) {
      this.leader = leader;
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

    public TeamSummaryDto build() {
      return new TeamSummaryDto(this);
    }
  }
}
