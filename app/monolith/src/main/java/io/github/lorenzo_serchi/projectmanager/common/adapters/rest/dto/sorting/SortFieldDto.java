/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting;

import jakarta.annotation.Nonnull;

/** Marker interface for a sort field enumeration. */
public interface SortFieldDto {
  @Nonnull
  String name();
}
