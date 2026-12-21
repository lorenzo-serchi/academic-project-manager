/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

public abstract sealed class SpaceMemberEvent extends AbstractDomainEvent<SpaceMemberIdExt>
    permits SpaceMemberCreated {

  SpaceMemberEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull SpaceMemberIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
