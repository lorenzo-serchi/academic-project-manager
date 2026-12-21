/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public abstract sealed class TeamMemberEvent extends AbstractDomainEvent<TeamMemberIdExt>
    permits TeamMemberCreated, TeamMemberPublishingConsentChanged, TeamMemberTombstoned {

  TeamMemberEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull TeamMemberIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
