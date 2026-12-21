/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;

public final class ResourceCommentTombstoned extends ResourceCommentEvent {

  ResourceCommentTombstoned(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull ResourceCommentIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
