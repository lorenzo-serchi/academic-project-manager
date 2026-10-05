/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementIdExt;

public abstract sealed class AnnouncementEvent extends AbstractDomainEvent<AnnouncementIdExt>
    permits AnnouncementCreated, AnnouncementTombstoned {

  AnnouncementEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull AnnouncementIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
