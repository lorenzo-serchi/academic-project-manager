/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import jakarta.annotation.Nullable;

public interface BaseEntity {

  @Nullable
  Long id();
}
