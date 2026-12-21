/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label.dto.LabelCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label.dto.LabelEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label.dto.LabelTombstonedDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelTombstoned;

@ApplicationScoped
public class LabelEventMapper implements DomainEventMapper<LabelIdExt, LabelEvent, LabelEventDto> {

  @Override
  public @Nonnull LabelEventDto toDto(@Nonnull LabelEvent event) {
    return switch (event) {
      case LabelCreated labelCreated -> serializeEvent(labelCreated);
      case LabelTombstoned labelTombstoned -> serializeEvent(labelTombstoned);
    };
  }

  private @Nonnull LabelCreatedDto serializeEvent(@Nonnull LabelCreated labelCreated) {
    return new LabelCreatedDto(
        labelCreated.id(), labelCreated.timestamp(), labelCreated.aggregateId().toString());
  }

  private @Nonnull LabelTombstonedDto serializeEvent(@Nonnull LabelTombstoned labelTombstoned) {
    return new LabelTombstonedDto(
        labelTombstoned.id(),
        labelTombstoned.timestamp(),
        labelTombstoned.aggregateId().toString());
  }
}
