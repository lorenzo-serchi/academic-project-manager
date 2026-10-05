/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public abstract sealed class TeamMemberEvent extends AbstractDomainEvent<TeamMemberIdExt>
    permits TeamMemberCreated, TeamMemberPublishingConsentChanged, TeamMemberTombstoned {

  TeamMemberEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull TeamMemberIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
