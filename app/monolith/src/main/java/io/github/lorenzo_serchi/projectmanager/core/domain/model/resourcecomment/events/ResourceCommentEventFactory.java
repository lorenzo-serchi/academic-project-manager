/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;

public final class ResourceCommentEventFactory extends DomainEventFactory {

  public ResourceCommentEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull ResourceCommentCreated commentCreated(
      @Nonnull ResourceComment comment, @Nonnull Instant timestamp) {
    return new ResourceCommentCreated(randomId(), timestamp, comment.getCommentId());
  }

  public static @Nonnull ResourceCommentTombstoned commentTombstoned(
      @Nonnull ResourceComment comment, @Nonnull Instant timestamp) {
    return new ResourceCommentTombstoned(randomId(), timestamp, comment.getCommentId());
  }
}
