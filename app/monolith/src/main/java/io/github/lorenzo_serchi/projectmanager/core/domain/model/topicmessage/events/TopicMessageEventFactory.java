/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;

public final class TopicMessageEventFactory extends DomainEventFactory {

  private TopicMessageEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull TopicMessageCreated messageCreated(
      @Nonnull TopicMessage message, @Nonnull Instant timestamp) {
    return new TopicMessageCreated(
        randomId(),
        timestamp,
        message.getMessageId(),
        Objects.requireNonNull(message.getText()),
        message.getCreatorUserId(),
        message.getParentMessageId());
  }
}
