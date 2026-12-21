/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;

public abstract sealed class TopicMessageEvent extends AbstractDomainEvent<TopicMessageIdExt>
    permits TopicMessageCreated {

  TopicMessageEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull TopicMessageIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
