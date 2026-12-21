/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embeddable;
import java.util.Objects;
import java.util.StringJoiner;

@Embeddable
public class SpacePreferences {

  private static final boolean DEFAULT_ALLOW_TASK_PROPOSAL = false;
  private static final byte DEFAULT_TEAM_MEMBERSHIPS_LIMIT = 1;

  private boolean allowTaskProposal;

  private byte teamMembershipsLimit;

  protected SpacePreferences() {}

  private SpacePreferences(@Nonnull Builder builder) {
    allowTaskProposal = builder.allowTaskProposal;
    teamMembershipsLimit = builder.teamMembershipsLimit;
  }

  public static @Nonnull SpacePreferences ofDefault() {
    return SpacePreferences.newBuilder().build();
  }

  public static @Nonnull SpacePreferences copyOf(@Nonnull SpacePreferences preferences) {
    final Builder builder = SpacePreferences.newBuilder();
    builder.allowTaskProposal = preferences.allowTaskProposal;
    builder.teamMembershipsLimit = preferences.teamMembershipsLimit;
    return builder.build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public boolean getAllowTaskProposal() {
    return allowTaskProposal;
  }

  public byte getTeamMembershipsLimit() {
    return teamMembershipsLimit;
  }

  @Override
  public int hashCode() {
    return Objects.hash(allowTaskProposal, teamMembershipsLimit);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpacePreferences that)) return false;
    return allowTaskProposal == that.allowTaskProposal
        && teamMembershipsLimit == that.teamMembershipsLimit;
  }

  @Override
  public String toString() {
    return new StringJoiner(",")
        .add("allowTaskProposal=" + allowTaskProposal)
        .add("teamMembershipsLimit=" + teamMembershipsLimit)
        .toString();
  }

  public static final class Builder {

    private boolean allowTaskProposal = DEFAULT_ALLOW_TASK_PROPOSAL;
    private byte teamMembershipsLimit = DEFAULT_TEAM_MEMBERSHIPS_LIMIT;

    private Builder() {}

    public Builder allowTaskProposal(boolean allowTaskProposal) {
      this.allowTaskProposal = allowTaskProposal;
      return this;
    }

    public Builder teamMembershipsLimit(byte maxTeamsPerCandidate) {
      this.teamMembershipsLimit = maxTeamsPerCandidate;
      return this;
    }

    public @Nonnull SpacePreferences build() {
      return new SpacePreferences(this);
    }
  }
}
