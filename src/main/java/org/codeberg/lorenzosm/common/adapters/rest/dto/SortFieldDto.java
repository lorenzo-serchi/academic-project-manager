/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.dto;

import jakarta.annotation.Nonnull;

/** Marker interface for a sort field enumeration. */
public interface SortFieldDto {
  @Nonnull
  String name();
}