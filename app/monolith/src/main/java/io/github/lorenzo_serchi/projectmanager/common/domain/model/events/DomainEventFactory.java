/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.events;

import jakarta.annotation.Nonnull;
import java.util.UUID;

public abstract class DomainEventFactory {

  protected DomainEventFactory() {}

  protected static @Nonnull String randomId() {
    return UUID.randomUUID().toString();
  }
}
