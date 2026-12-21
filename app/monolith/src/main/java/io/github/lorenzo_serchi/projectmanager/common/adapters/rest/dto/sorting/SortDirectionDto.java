/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SortDirection",
    description =
        """
        Sorting direction/order. Exact semantics vary by the sorted optionalField. Values (case-insensitive):
        • asc - Ascending order.
        • desc - Descending order.""")
public enum SortDirectionDto {
  ASC,
  DESC
}
