/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model;

import jakarta.annotation.Nonnull;
import java.util.UUID;

public abstract class DomainModelFactory {

  protected DomainModelFactory() {}

  // FIXME [performance] don't use UUIDv4, prefer UUIDv7 for less index fragmentation (or find
  //  an alternative for public-facing identifiers)
  protected static @Nonnull String randomId() {
    return UUID.randomUUID().toString();
  }
}
