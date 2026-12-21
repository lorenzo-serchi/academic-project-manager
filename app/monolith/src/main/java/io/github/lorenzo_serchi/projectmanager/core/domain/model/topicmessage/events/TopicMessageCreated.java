/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.events;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TopicMessageCreated extends TopicMessageEvent {

  private final TopicMessageIdExt parentMessageId;
  private final TopicMessageText messageText;
  private final UserIdExt userId;

  TopicMessageCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TopicMessageIdExt aggregateId,
      @Nonnull TopicMessageText messageText,
      @Nonnull UserIdExt userId,
      @Nullable TopicMessageIdExt parentMessageId) {
    super(id, timestamp, aggregateId);
    this.parentMessageId = parentMessageId;
    this.messageText = messageText;
    this.userId = userId;
  }

  public @Nullable TopicMessageIdExt parentMessageId() {
    return parentMessageId;
  }

  public @Nonnull TopicMessageText messageText() {
    return messageText;
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }
}
