/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.label.dto.LabelCreatedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.label.dto.LabelEventDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.label.dto.LabelTombstonedDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelCreated;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelTombstoned;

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
