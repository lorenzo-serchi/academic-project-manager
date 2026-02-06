/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public final class TeamFactory extends DomainModelFactory {

  private TeamFactory() {}

  static @Nonnull TeamMember initializeCollaborator(
      @Nonnull Team team, boolean publishingConsent, @Nonnull SpaceMember spaceMember) {
    return new TeamMember(TeamMemberId.of(randomId()), team, false, publishingConsent,
        spaceMember);
  }

  static @Nonnull TeamMember initializeLeader(
      @Nonnull Team team, boolean publishingConsent, @Nonnull SpaceMember spaceMember) {
    return new TeamMember(TeamMemberId.of(randomId()), team, true, publishingConsent, spaceMember);
  }

  public static @Nonnull Team.Builder initializeTeam(@Nonnull Space space, @Nonnull SpaceMember creator) {
    return Team.newBuilder(TeamId.of(randomId()), space, creator);
  }
}
