/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.messaging;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.DomainEventDto;
import org.codeberg.lorenzosm.common.domain.model.EntityId;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;

public interface DomainEventMapper<
    I extends EntityId, E extends DomainEvent<I>, D extends DomainEventDto> {

  @Nonnull
  D toDto(@Nonnull E event);
}
