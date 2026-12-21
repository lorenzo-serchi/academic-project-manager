/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Transient;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEvent;

/**
 * Represents an Aggregate Root in DDD. Defines an identifier, a version, and capabilities to hold
 * Domain Events.
 */
public abstract class AggregateRoot<I extends EntityIdExt, E extends DomainEvent<I>>
    extends AbstractVersionedBaseEntity {

  @Transient private final Set<E> events = new HashSet<>();

  protected final void raiseEvent(@Nonnull E event) {
    events.add(event);
  }

  public final boolean hasRaisedEventOfType(@Nonnull Class<? extends E> eventType) {
    return events.stream().anyMatch(e -> e.getClass().equals(eventType));
  }

  /** Returns and clears the events raised by this Aggregate. */
  public final @Nonnull Set<E> extractDomainEvents() {
    final Set<E> copy = Set.copyOf(events);
    events.clear();
    return copy;
  }

  public final @Nonnull Set<E> getDomainEvents() {
    return Set.copyOf(events);
  }
}
