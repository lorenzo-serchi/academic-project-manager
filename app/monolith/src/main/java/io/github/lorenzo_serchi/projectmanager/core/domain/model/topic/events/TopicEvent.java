/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;

public abstract sealed class TopicEvent extends AbstractDomainEvent<TopicIdExt>
    permits LabelAssignedToTopic, LabelRemovedFromTopic, TopicCreated {

  TopicEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TopicIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
