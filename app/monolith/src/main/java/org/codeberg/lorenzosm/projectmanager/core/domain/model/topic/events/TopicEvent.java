/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;

public abstract sealed class TopicEvent extends AbstractDomainEvent<TopicIdExt>
    permits LabelAssignedToTopic, LabelRemovedFromTopic, TopicCreated {

  TopicEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TopicIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
