/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.domain.model.events;

import jakarta.annotation.Nonnull;
import java.util.UUID;

public abstract class DomainEventFactory {

  protected DomainEventFactory() {}

  protected static @Nonnull String randomId() {
    return UUID.randomUUID().toString();
  }
}
