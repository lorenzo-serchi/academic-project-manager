/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.application.util.NonNullableUpdate;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageText;

public final class TopicMessageUpdateCommand {
  private final TopicMessageIdExt messageId;
  private final NonNullableUpdate<TopicMessageText> messageText;

  private TopicMessageUpdateCommand(@Nonnull Builder builder) {
    messageId = Objects.requireNonNull(builder.messageId);
    messageText = builder.messageText;
  }

  public static @Nonnull Builder newBuilder(@Nonnull TopicMessageIdExt messageId) {
    return new Builder(messageId);
  }

  public @Nonnull TopicMessageIdExt messageId() {
    return messageId;
  }

  public @Nullable NonNullableUpdate<TopicMessageText> messageText() {
    return messageText;
  }

  public static final class Builder {
    private final TopicMessageIdExt messageId;
    private NonNullableUpdate<TopicMessageText> messageText;

    private Builder(@Nonnull TopicMessageIdExt messageId) {
      this.messageId = messageId;
    }

    public Builder messageText(@Nonnull TopicMessageText messageText) {
      this.messageText = NonNullableUpdate.of(messageText);
      return this;
    }

    public @Nonnull TopicMessageUpdateCommand build() {
      return new TopicMessageUpdateCommand(this);
    }
  }
}
