/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement.events;

import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;

public abstract sealed class AnnouncementEvent extends AbstractDomainEvent<AnnouncementId>
    permits AnnouncementCreated {

  protected AnnouncementEvent(String id, Instant timestamp, AnnouncementId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
