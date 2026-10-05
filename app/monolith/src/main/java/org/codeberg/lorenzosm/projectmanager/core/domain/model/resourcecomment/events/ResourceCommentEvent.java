/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;

public abstract sealed class ResourceCommentEvent extends AbstractDomainEvent<ResourceCommentIdExt>
    permits ResourceCommentCreated, ResourceCommentTombstoned {

  ResourceCommentEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull ResourceCommentIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
