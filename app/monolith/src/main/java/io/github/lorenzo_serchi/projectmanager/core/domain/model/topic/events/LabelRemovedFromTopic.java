/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;

public final class LabelRemovedFromTopic extends TopicEvent {

  private final LabelIdExt labelId;

  LabelRemovedFromTopic(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TopicIdExt aggregateId,
      @Nonnull LabelIdExt labelId) {
    super(id, timestamp, aggregateId);
    this.labelId = Objects.requireNonNull(labelId);
  }

  public @Nonnull LabelIdExt labelId() {
    return labelId;
  }
}
