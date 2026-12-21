/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

public final class TeamMemberFactory extends DomainModelFactory {

  private TeamMemberFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull TeamMember initializeLeader(
      @Nonnull Team team,
      @Nonnull SpaceMember spaceMember,
      boolean publishingConsent,
      @Nonnull Instant now) {
    return TeamMember.of(
        TeamMemberIdExt.of(randomId()), team, spaceMember, true, publishingConsent, now);
  }

  public static @Nonnull TeamMember initializeCollaborator(
      @Nonnull Team team,
      @Nonnull SpaceMember spaceMember,
      boolean publishingConsent,
      @Nonnull Instant now) {
    return TeamMember.of(
        TeamMemberIdExt.of(randomId()), team, spaceMember, false, publishingConsent, now);
  }
}
