/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TopicMessageCreationCommand {

  private final TopicIdExt topicId;
  private final TopicMessageText text;
  private final UserIdExt creatorUserId;
  private final TopicMessageIdExt parentMessageId;

  private TopicMessageCreationCommand(@Nonnull Builder builder) {
    // FIXME [api] topicId is not always necessary (e.g., when replying)
    topicId = Objects.requireNonNull(builder.topicId);
    text = Objects.requireNonNull(builder.text);
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
    parentMessageId = builder.parentMessageId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull TopicIdExt topicId() {
    return topicId;
  }

  public @Nonnull TopicMessageText text() {
    return text;
  }

  public @Nonnull UserIdExt creatorUserId() {
    return creatorUserId;
  }

  public @Nullable TopicMessageIdExt parentMessageId() {
    return parentMessageId;
  }

  public static final class Builder {

    private TopicIdExt topicId;
    private TopicMessageText text;
    private UserIdExt creatorUserId;
    private TopicMessageIdExt parentMessageId;

    private Builder() {}

    public Builder topicId(@Nonnull TopicIdExt topicId) {
      this.topicId = topicId;
      return this;
    }

    public Builder text(@Nonnull TopicMessageText text) {
      this.text = text;
      return this;
    }

    public Builder creatorUserId(@Nonnull UserIdExt creatorUserId) {
      this.creatorUserId = creatorUserId;
      return this;
    }

    public Builder parentMessageId(@Nullable TopicMessageIdExt parentMessageId) {
      this.parentMessageId = parentMessageId;
      return this;
    }

    public @Nonnull TopicMessageCreationCommand build() {
      return new TopicMessageCreationCommand(this);
    }
  }
}
