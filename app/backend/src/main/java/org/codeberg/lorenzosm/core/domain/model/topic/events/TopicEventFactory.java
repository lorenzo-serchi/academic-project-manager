/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.topic.MessageId;
import org.codeberg.lorenzosm.core.domain.model.topic.MessageText;
import org.codeberg.lorenzosm.core.domain.model.topic.TopicId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TopicEventFactory extends DomainEventFactory {

  private TopicEventFactory() {}

  public static @Nonnull MessageCreated messageCreated(
      @Nonnull TopicId topicId,
      @Nonnull MessageText messageText,
      @Nonnull UserId userId,
      @Nullable MessageId parentMessageId) {
    return new MessageCreated(
        randomId(), Instant.now(), topicId, messageText, userId, parentMessageId);
  }
}
