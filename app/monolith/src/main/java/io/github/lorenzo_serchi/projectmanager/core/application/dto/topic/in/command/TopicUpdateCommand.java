/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicBody;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;

public class TopicUpdateCommand {

  private final TopicIdExt topicId;
  private final NonNullableUpdate<TopicTitle> title;
  private final NonNullableUpdate<TopicBody> body;
  private final NonNullableUpdate<TopicUrgency> urgency;
  private final NonNullableUpdate<Boolean> locked;

  private TopicUpdateCommand(Builder builder) {
    topicId = Objects.requireNonNull(builder.topicId);
    title = builder.title;
    body = builder.body;
    urgency = builder.urgency;
    locked = builder.locked;
  }

  public static @Nonnull Builder newBuilder(@Nonnull TopicIdExt topicId) {
    return new Builder(topicId);
  }

  public @Nonnull TopicIdExt topicId() {
    return topicId;
  }

  public @Nullable NonNullableUpdate<TopicTitle> title() {
    return title;
  }

  public @Nullable NonNullableUpdate<TopicBody> body() {
    return body;
  }

  public @Nullable NonNullableUpdate<TopicUrgency> urgency() {
    return urgency;
  }

  public @Nullable NonNullableUpdate<Boolean> locked() {
    return locked;
  }

  public static final class Builder {

    private final TopicIdExt topicId;
    private NonNullableUpdate<TopicTitle> title;
    private NonNullableUpdate<TopicBody> body;
    private NonNullableUpdate<TopicUrgency> urgency;
    private NonNullableUpdate<Boolean> locked;

    private Builder(@Nonnull TopicIdExt topicId) {
      this.topicId = topicId;
    }

    public Builder title(@Nonnull TopicTitle title) {
      this.title = NonNullableUpdate.of(title);
      return this;
    }

    public Builder body(@Nonnull TopicBody body) {
      this.body = NonNullableUpdate.of(body);
      return this;
    }

    public Builder urgency(@Nonnull TopicUrgency urgency) {
      this.urgency = NonNullableUpdate.of(urgency);
      return this;
    }

    public Builder locked(@Nonnull Boolean locked) {
      this.locked = NonNullableUpdate.of(locked);
      return this;
    }

    public TopicUpdateCommand build() {
      return new TopicUpdateCommand(this);
    }
  }
}
