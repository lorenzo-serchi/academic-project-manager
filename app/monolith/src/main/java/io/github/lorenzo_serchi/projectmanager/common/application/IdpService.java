/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public interface IdpService {

  /** Signals the IdP to tombstone the user. */
  boolean tombstoneUser(@Nonnull UserIdExt userId);
}
