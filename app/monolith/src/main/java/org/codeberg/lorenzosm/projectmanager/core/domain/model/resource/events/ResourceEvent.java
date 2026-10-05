/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;

public abstract sealed class ResourceEvent extends AbstractDomainEvent<ResourceIdExt>
    permits LabelAssignedToResource,
        LabelRemovedFromResource,
        ResourceArchived,
        ResourceCreated,
        ResourceDeleted,
        ResourceMoved,
        ResourceRenamed {

  ResourceEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull ResourceIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
