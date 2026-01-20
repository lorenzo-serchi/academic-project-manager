/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;

public record UpdateSortRule(
    @Nonnull UpdateSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Update> {

  public enum UpdateSortField implements SortField {
    CREATED_AT,
  }
}
