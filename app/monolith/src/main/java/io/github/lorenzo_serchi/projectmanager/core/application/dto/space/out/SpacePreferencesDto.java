/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpacePreferences",
    description = "Represents preferences that alter a space's behavior.")
@JsonDeserialize(builder = SpacePreferencesDto.Builder.class)
public class SpacePreferencesDto implements ApplicationDto {

  public static final String ALLOW_TASK_PROPOSAL_KEY = "allowTaskProposal";
  public static final String TEAM_MEMBERSHIPS_LIMIT_KEY = "teamMembershipsLimit";

  // TODO [api] make this patchable
  @Schema(description = "Whether team leaders can propose tasks to the organizer.", readOnly = true)
  @JsonProperty(ALLOW_TASK_PROPOSAL_KEY)
  private final @NotNull Boolean allowTaskProposal;

  // TODO [api] make this patchable
  @Schema(
      description = "Limit to the (total) number of teams a candidate can join in the space.",
      readOnly = true)
  @JsonProperty(TEAM_MEMBERSHIPS_LIMIT_KEY)
  private final @NotNull Byte teamMembershipsLimit;

  private SpacePreferencesDto(@Nonnull Builder builder) {
    allowTaskProposal = builder.allowTaskProposal;
    teamMembershipsLimit = builder.teamMembershipsLimit;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public boolean allowTaskProposal() {
    return allowTaskProposal;
  }

  public byte teamMembershipsLimit() {
    return teamMembershipsLimit;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private Boolean allowTaskProposal;
    private Byte teamMembershipsLimit;

    private Builder() {}

    @JsonProperty(ALLOW_TASK_PROPOSAL_KEY)
    public Builder allowTaskProposal(@Nonnull Boolean allowTaskProposal) {
      this.allowTaskProposal = allowTaskProposal;
      return this;
    }

    @JsonProperty(TEAM_MEMBERSHIPS_LIMIT_KEY)
    public Builder teamMembershipsLimit(@Nonnull Byte teamMembershipsLimit) {
      this.teamMembershipsLimit = teamMembershipsLimit;
      return this;
    }

    public @Nonnull SpacePreferencesDto build() {
      return new SpacePreferencesDto(this);
    }
  }
}
