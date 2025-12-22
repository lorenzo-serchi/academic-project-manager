/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.EntityId;

public abstract class AbstractDomainEvent<I extends EntityId> implements DomainEvent<I> {

  private final String id;
  private final Instant timestamp;
  private final I aggregateId;

  protected AbstractDomainEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull I aggregateId) {
    this.id = id;
    this.timestamp = timestamp;
    this.aggregateId = aggregateId;
  }

  @Override
  public String id() {
    return id;
  }

  @Override
  public Instant timestamp() {
    return timestamp;
  }

  @Override
  public I aggregateId() {
    return aggregateId;
  }
}
