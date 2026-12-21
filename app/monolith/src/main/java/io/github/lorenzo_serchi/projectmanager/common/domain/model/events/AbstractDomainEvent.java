/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;

public abstract class AbstractDomainEvent<I extends EntityIdExt> implements DomainEvent<I> {

  private final String id;
  private final Instant timestamp;
  private final I aggregateId;

  protected AbstractDomainEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull I aggregateId) {
    this.id = Objects.requireNonNull(id);
    this.timestamp = Objects.requireNonNull(timestamp);
    this.aggregateId = Objects.requireNonNull(aggregateId);
  }

  @Override
  public @Nonnull String id() {
    return id;
  }

  @Override
  public @Nonnull Instant timestamp() {
    return timestamp;
  }

  @Override
  public @Nonnull I aggregateId() {
    return aggregateId;
  }
}
