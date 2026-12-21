/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application;

/**
 * Marker interface for entity DTOs.
 *
 * <p>Entity DTOs are used to mitigate over-fetching information from the data layer.
 */
public interface EntityDto {

  long id();
}
