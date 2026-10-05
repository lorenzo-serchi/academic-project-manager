/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.domain.model.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.EntityIdExt;

public interface DomainEvent<I extends EntityIdExt> {

  @Nonnull
  String id();

  @Nonnull
  Instant timestamp();

  @Nonnull
  I aggregateId();
}
