/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamMemberSummary",
    description = "Represents essential information of a team member.")
@JsonDeserialize(builder = TeamMemberSummaryDto.Builder.class)
public class TeamMemberSummaryDto implements ApplicationDto {

  @Schema(description = "User summary of the team member.", readOnly = true)
  private final UserSummaryDto user;

  @Schema(description = "Defines whether the team member is a leader in the team.", readOnly = true)
  private final @NotNull Boolean leader;

  @Schema(
      description = "Defines whether the team member gives publishing consent.",
      readOnly = true)
  private final Boolean publishingConsent;

  private TeamMemberSummaryDto(Builder builder) {
    user = builder.user;
    leader = builder.leader;
    publishingConsent = builder.publishingConsent;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UserSummaryDto getUser() {
    return user;
  }

  public @Nonnull Boolean getLeader() {
    return leader;
  }

  public @Nonnull Boolean getPublishingConsent() {
    return publishingConsent;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private UserSummaryDto user;
    private Boolean leader;
    private Boolean publishingConsent;

    private Builder() {}

    public Builder user(@Nonnull UserSummaryDto user) {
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

    public TeamMemberSummaryDto build() {
      return new TeamMemberSummaryDto(this);
    }
  }
}
