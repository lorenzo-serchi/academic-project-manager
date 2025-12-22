/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;

public abstract sealed class SpaceMemberEvent extends AbstractDomainEvent<SpaceMemberId>
    permits SpaceMemberCreated {

  protected SpaceMemberEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull SpaceMemberId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
