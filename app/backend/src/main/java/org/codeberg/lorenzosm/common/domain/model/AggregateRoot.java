/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;

public abstract class AggregateRoot<I extends EntityId, E extends DomainEvent<I>>
    extends AbstractBaseEntity {

  @Transient
  private final Set<E> events = new HashSet<>();

  @Version
  private Integer version;

  protected final void raiseEvent(@Nonnull E event) {
    events.add(event);
  }

  public final Set<E> extractDomainEvents() {
    final Set<E> copy = Set.copyOf(events);
    events.clear();
    return copy;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), version);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AggregateRoot<?, ?> that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(version, that.version);
  }
}
