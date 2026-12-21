/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public abstract class UserEvent extends AbstractDomainEvent<UserIdExt> {

  UserEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull UserIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
