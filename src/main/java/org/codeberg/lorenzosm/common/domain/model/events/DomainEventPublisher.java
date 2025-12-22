/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.events;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.EntityId;

public interface DomainEventPublisher<I extends EntityId, E extends DomainEvent<I>> {

  void publish(@Nonnull E event);

  void publish(@Nonnull Set<E> events);
}
