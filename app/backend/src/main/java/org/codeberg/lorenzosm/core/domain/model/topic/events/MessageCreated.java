/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.topic.MessageId;
import org.codeberg.lorenzosm.core.domain.model.topic.MessageText;
import org.codeberg.lorenzosm.core.domain.model.topic.TopicId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class MessageCreated extends TopicEvent {

  private final MessageId parentMessageId;
  private final MessageText messageText;
  private final UserId userId;

  MessageCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TopicId aggregateId,
      @Nonnull MessageText messageText,
      @Nonnull UserId userId,
      @Nullable MessageId parentMessageId) {
    super(id, timestamp, aggregateId);
    this.parentMessageId = parentMessageId;
    this.messageText = messageText;
    this.userId = userId;
  }

  public @Nullable MessageId parentMessageId() {
    return parentMessageId;
  }

  public @Nonnull MessageText messageText() {
    return messageText;
  }

  public @Nonnull UserId userId() {
    return userId;
  }
}
