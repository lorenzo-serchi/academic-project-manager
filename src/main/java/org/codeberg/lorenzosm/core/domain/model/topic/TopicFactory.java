/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public final class TopicFactory extends DomainModelFactory {

  private TopicFactory() {}

  static @Nonnull Message initializeMessage(
      @Nonnull Topic topic, @Nonnull MessageText messageText, @Nonnull SpaceMember creator) {
    return new Message(MessageId.of(randomId()), topic, messageText, creator);
  }
}
