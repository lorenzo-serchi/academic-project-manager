/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SortDirection", description = "Represents a sorting direction. Exact semantics vary by type of the sorted field.")
public enum SortDirectionDto {
  ASC,
  DESC
}
