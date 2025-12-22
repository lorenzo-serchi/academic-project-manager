/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.topic.TopicId;

public abstract sealed class TopicEvent extends AbstractDomainEvent<TopicId> permits
    MessageCreated {

  protected TopicEvent(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TopicId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
