/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import java.util.UUID;

public abstract class ModelFactory {

  protected ModelFactory() {}

  // FIXME: [performance] don't use UUIDv4, prefer UUIDv7 for less index fragmentation (or find
  // an alternative for public ids...)
  protected static String randomId() {
    return UUID.randomUUID().toString();
  }
}
