/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import java.util.UUID;

public abstract class DomainEventFactory {

  protected DomainEventFactory() {}

  protected static String randomId() {
    return UUID.randomUUID().toString();
  }
}
