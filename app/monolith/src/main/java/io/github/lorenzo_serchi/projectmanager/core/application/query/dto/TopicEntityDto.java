/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;

public record TopicEntityDto(
    // non-optional fields
    long id,
    @Nonnull TopicIdExt topicId,
    @Nonnull TopicTitle title,
    @Nonnull String bodySummary,
    @Nonnull TopicUrgency urgency,
    @Nonnull Boolean locked,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull Instant lastActiveAt,
    @Nonnull Integer messagesCount,
    // optional fields
    @Nullable SpaceMemberEntityDto creator,
    @Nullable CursoredPage<LabelEntityDto> labels,
    @Nullable CursoredPage<TopicMessageEntityDto> rootMessages)
    implements EntityDto {

  private TopicEntityDto(Builder builder) {
    this(
        builder.id,
        builder.topicId,
        builder.title,
        builder.bodySummary,
        builder.urgency,
        builder.locked,
        builder.createdAt,
        builder.modifiedAt,
        builder.lastActiveAt,
        builder.messagesCount,
        builder.creator,
        builder.labels,
        builder.rootMessages);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private TopicIdExt topicId;
    private TopicTitle title;
    private String bodySummary;
    private TopicUrgency urgency;
    private Boolean locked;
    private Instant createdAt;
    private Instant modifiedAt;
    private Instant lastActiveAt;
    private Integer messagesCount;
    private SpaceMemberEntityDto creator;
    private CursoredPage<LabelEntityDto> labels;
    private CursoredPage<TopicMessageEntityDto> rootMessages;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder topicId(@Nonnull TopicIdExt topicId) {
      this.topicId = topicId;
      return this;
    }

    public Builder title(@Nonnull TopicTitle title) {
      this.title = title;
      return this;
    }

    public Builder bodySummary(@Nonnull String bodySummary) {
      this.bodySummary = bodySummary;
      return this;
    }

    public Builder urgency(@Nonnull TopicUrgency urgency) {
      this.urgency = urgency;
      return this;
    }

    public Builder locked(boolean locked) {
      this.locked = locked;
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

    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    public Builder messagesCount(int messageCount) {
      this.messagesCount = messageCount;
      return this;
    }

    public Builder creator(@Nullable SpaceMemberEntityDto creator) {
      this.creator = creator;
      return this;
    }

    public Builder labels(@Nullable CursoredPage<LabelEntityDto> labels) {
      this.labels = labels;
      return this;
    }

    public Builder rootMessages(@Nullable CursoredPage<TopicMessageEntityDto> rootMessages) {
      this.rootMessages = rootMessages;
      return this;
    }

    public TopicEntityDto build() {
      return new TopicEntityDto(this);
    }
  }
}
