/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SortDirection",
    description = """
        Sorting direction/order. Exact semantics vary by the sorted field. Values (case-insensitive):
        \n• asc - Ascending order.
        \n• desc - Descending order.""")
public enum SortDirectionDto {
  ASC,
  DESC
}
