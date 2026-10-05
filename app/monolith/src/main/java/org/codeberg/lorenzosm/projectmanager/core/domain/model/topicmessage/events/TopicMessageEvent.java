/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;

public abstract sealed class TopicMessageEvent extends AbstractDomainEvent<TopicMessageIdExt>
    permits TopicMessageCreated {

  TopicMessageEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull TopicMessageIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
