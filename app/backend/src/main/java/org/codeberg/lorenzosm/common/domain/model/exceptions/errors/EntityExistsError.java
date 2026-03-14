/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.exceptions.errors;

import jakarta.annotation.Nonnull;

public interface EntityExistsError {

  @Nonnull
  String errorId();
}
