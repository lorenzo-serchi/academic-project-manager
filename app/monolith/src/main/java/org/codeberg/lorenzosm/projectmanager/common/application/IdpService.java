/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.application;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public interface IdpService {

  /** Signals the IdP to tombstone the user. */
  boolean tombstoneUser(@Nonnull UserIdExt userId);
}
