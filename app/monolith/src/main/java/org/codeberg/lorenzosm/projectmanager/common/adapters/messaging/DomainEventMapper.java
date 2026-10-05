/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.messaging;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.dto.DomainEventDto;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.EntityIdExt;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.DomainEvent;

@FunctionalInterface
public interface DomainEventMapper<
    I extends EntityIdExt, E extends DomainEvent<I>, D extends DomainEventDto> {

  @Nonnull
  D toDto(@Nonnull E event);
}
