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

@Schema(name = "TeamMember", description = "A member of a team.")
@JsonDeserialize(builder = TeamMemberDto.Builder.class)
public class TeamMemberDto implements ApplicationDto {

  @Schema(description = "Identifier of the team that the team member belongs to.", readOnly = true)
  private final @NotNull String teamId;

  @Schema(description = "User summary of the team member.", readOnly = true)
  private final UserSummaryDto user;

  @Schema(description = "Defines whether the team member is a leader in the team.", readOnly = true)
  private final @NotNull Boolean leader;

  @Schema(description = "Defines whether the team member gives publishing consent.")
  @NotNull(message = "{team_member.dto.publishing_consent.required}")
  private final Boolean publishingConsent;

  @Schema(description = "Date the team member joined the team.", readOnly = true)
  private final @NotNull Instant joinedAt;

  private TeamMemberDto(Builder builder) {
    teamId = builder.teamId;
    user = builder.user;
    leader = builder.leader;
    publishingConsent = builder.publishingConsent;
    joinedAt = builder.joinedAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getTeamId() {
    return teamId;
  }

  public @Nullable UserSummaryDto getUser() {
    return user;
  }

  public @Nonnull Boolean getLeader() {
    return leader;
  }

  public @Nonnull Boolean getPublishingConsent() {
    return publishingConsent;
  }

  public @Nonnull Instant getJoinedAt() {
    return joinedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamMemberDto that)) return false;
    return Objects.equals(teamId, that.teamId)
        && Objects.equals(user, that.user)
        && Objects.equals(leader, that.leader)
        && Objects.equals(publishingConsent, that.publishingConsent)
        && Objects.equals(joinedAt, that.joinedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(teamId, user, leader, publishingConsent, joinedAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String teamId;
    private UserSummaryDto user;
    private boolean leader;
    private Boolean publishingConsent;
    private Instant joinedAt;

    private Builder() {}

    public Builder teamId(@Nonnull String teamId) {
      this.teamId = teamId;
      return this;
    }

    public Builder user(@Nullable UserSummaryDto user) {
      this.user = user;
      return this;
    }

    public Builder leader(@Nonnull Boolean leader) {
      this.leader = leader;
      return this;
    }

    public Builder publishingConsent(@Nonnull Boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return this;
    }

    public Builder joinedAt(@Nonnull Instant joinedAt) {
      this.joinedAt = joinedAt;
      return this;
    }

    public TeamMemberDto build() {
      return new TeamMemberDto(this);
    }
  }
}
