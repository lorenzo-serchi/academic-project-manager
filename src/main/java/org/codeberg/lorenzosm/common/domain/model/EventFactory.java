/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import java.util.UUID;

public abstract class EventFactory {

  protected EventFactory() {}

  protected static String randomId() {
    return UUID.randomUUID().toString();
  }
}
