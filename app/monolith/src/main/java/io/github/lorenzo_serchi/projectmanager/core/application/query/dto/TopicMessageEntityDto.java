/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageText;

public record TopicMessageEntityDto(
    // non-optional fields
    long id,
    @Nonnull TopicMessageIdExt messageId,
    @Nonnull TopicMessageText text,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull SpaceMemberEntityDto creator,
    @Nullable TopicMessageIdExt parentMessageId,
    byte replyCount)
    implements EntityDto {

  private TopicMessageEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.messageId,
        builder.text,
        builder.createdAt,
        builder.modifiedAt,
        builder.creator,
        builder.parentMessageId,
        builder.replyCount);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private TopicMessageIdExt messageId;
    private TopicMessageText text;
    private Instant createdAt;
    private Instant modifiedAt;
    private SpaceMemberEntityDto creator;
    private TopicMessageIdExt parentMessageId;
    private byte replyCount;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder messageId(@Nonnull TopicMessageIdExt messageId) {
      this.messageId = messageId;
      return this;
    }

    public Builder text(@Nonnull TopicMessageText text) {
      this.text = text;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder creator(@Nonnull SpaceMemberEntityDto creator) {
      this.creator = creator;
      return this;
    }

    public Builder parentMessageId(@Nullable TopicMessageIdExt parentMessageId) {
      this.parentMessageId = parentMessageId;
      return this;
    }

    public Builder replyCount(byte replyCount) {
      this.replyCount = replyCount;
      return this;
    }

    public TopicMessageEntityDto build() {
      return new TopicMessageEntityDto(this);
    }
  }
}
