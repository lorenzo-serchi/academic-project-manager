/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;

public final class TeamMemberEventFactory extends DomainEventFactory {

  private TeamMemberEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull TeamMemberCreated teamMemberCreated(
      @Nonnull TeamMember teamMember, @Nonnull Instant timestamp) {
    return new TeamMemberCreated(
        randomId(), timestamp, teamMember.getTeamMemberId(), teamMember.getUserId());
  }

  public static @Nonnull TeamMemberPublishingConsentChanged publishingConsentChanged(
      @Nonnull TeamMember teamMember, @Nonnull Instant timestamp) {
    return new TeamMemberPublishingConsentChanged(
        randomId(), timestamp, teamMember.getTeamMemberId(), teamMember.getPublishingConsent());
  }

  public static @Nonnull TeamMemberTombstoned teamMemberTombstoned(
      @Nonnull TeamMember teamMember, @Nonnull Instant timestamp) {
    return new TeamMemberTombstoned(
        randomId(), timestamp, teamMember.getTeamMemberId(), teamMember.getUserId());
  }
}
