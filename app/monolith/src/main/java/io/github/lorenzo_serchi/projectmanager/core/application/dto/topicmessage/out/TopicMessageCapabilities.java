/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record TopicMessageCapabilities<C extends Capability<?>>(
    @Nonnull C canReply, @Nonnull C canChangeText, @Nonnull C canTombstone) {

  public TopicMessageCapabilities {
    Objects.requireNonNull(canReply);
    Objects.requireNonNull(canChangeText);
    Objects.requireNonNull(canTombstone);
  }
}
