/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment.dto.ResourceCommentCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment.dto.ResourceCommentEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment.dto.ResourceCommentTombstonedDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentTombstoned;

@ApplicationScoped
public class ResourceCommentEventMapper
    implements DomainEventMapper<
        ResourceCommentIdExt, ResourceCommentEvent, ResourceCommentEventDto> {

  @Override
  public @Nonnull ResourceCommentEventDto toDto(
      @Nonnull ResourceCommentEvent resourceCommentEvent) {
    return switch (resourceCommentEvent) {
      case ResourceCommentCreated resourceCommentCreated -> serializeEvent(resourceCommentCreated);
      case ResourceCommentTombstoned resourceCommentTombstoned ->
          serializeEvent(resourceCommentTombstoned);
    };
  }

  private @Nonnull ResourceCommentCreatedDto serializeEvent(
      @Nonnull ResourceCommentCreated resourceCommentCreated) {
    return new ResourceCommentCreatedDto(
        resourceCommentCreated.id(),
        resourceCommentCreated.aggregateId().toString(),
        resourceCommentCreated.timestamp());
  }

  private @Nonnull ResourceCommentTombstonedDto serializeEvent(
      @Nonnull ResourceCommentTombstoned resourceCommentTombstoned) {
    return new ResourceCommentTombstonedDto(
        resourceCommentTombstoned.id(),
        resourceCommentTombstoned.aggregateId().toString(),
        resourceCommentTombstoned.timestamp());
  }
}
