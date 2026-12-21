/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public final class TeamMemberPublishingConsentChanged extends TeamMemberEvent {

  private final boolean publishingConsent;

  TeamMemberPublishingConsentChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamMemberIdExt aggregateId,
      boolean publishingConsent) {
    super(id, timestamp, aggregateId);
    this.publishingConsent = publishingConsent;
  }

  public boolean publishingConsent() {
    return publishingConsent;
  }
}
