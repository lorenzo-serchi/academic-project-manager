/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.domain.model.events;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.EntityIdExt;

public interface DomainEventPublisher<I extends EntityIdExt, E extends DomainEvent<I>> {

  void publish(@Nonnull E event);

  void publish(@Nonnull Set<E> events);
}
