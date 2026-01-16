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

@Schema(
    name = "TeamMemberSummary",
    description = "Essential information of a team member (read-only).")
@JsonDeserialize(builder = TeamMemberSummaryDto.Builder.class)
public class TeamMemberSummaryDto implements ApplicationDto {

  @Schema(description = "User summary of the team member.", readOnly = true)
  private final UserSummaryDto user;

  @Schema(description = "Defines whether the team member is a leader in the team.", readOnly = true)
  private final @NotNull Boolean leader;

  @Schema(
      description = "Defines whether the team member gives publishing consent.",
      readOnly = true)
  private final @NotNull Boolean publishingConsent;

  @Schema(description = "Date the team member joined the team.", readOnly = true)
  private final @NotNull Instant joinedAt;

  private TeamMemberSummaryDto(Builder builder) {
    user = builder.user;
    leader = builder.leader;
    publishingConsent = builder.publishingConsent;
    joinedAt = builder.joinedAt;
  }

  public static Builder newBuilder() {
    return new Builder();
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
    if (!(o instanceof TeamMemberSummaryDto that)) return false;
    return Objects.equals(user, that.user)
        && Objects.equals(leader, that.leader)
        && Objects.equals(publishingConsent, that.publishingConsent)
        && Objects.equals(joinedAt, that.joinedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(user, leader, publishingConsent, joinedAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private UserSummaryDto user;
    private Boolean leader;
    private Boolean publishingConsent;
    private Instant joinedAt;

    private Builder() {}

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

    public TeamMemberSummaryDto build() {
      return new TeamMemberSummaryDto(this);
    }
  }
}
