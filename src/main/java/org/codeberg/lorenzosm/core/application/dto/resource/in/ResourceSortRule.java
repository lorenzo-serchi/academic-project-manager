/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;

public record ResourceSortRule(
    @Nonnull ResourceSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Resource> {

  public enum ResourceSortField implements SortField {
    NAME,
    SIZE,
    CREATED_AT,
  }
}
