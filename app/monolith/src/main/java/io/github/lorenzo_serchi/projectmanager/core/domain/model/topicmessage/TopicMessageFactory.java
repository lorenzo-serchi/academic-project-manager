/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;

public final class TopicMessageFactory extends DomainModelFactory {

  private TopicMessageFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull TopicMessage initializeMessage(
      @Nonnull Topic topic,
      @Nullable TopicMessage parentMessage,
      @Nonnull TopicMessageText messageText,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return TopicMessage.of(
        TopicMessageIdExt.of(randomId()), topic, parentMessage, messageText, creator, now);
  }
}
