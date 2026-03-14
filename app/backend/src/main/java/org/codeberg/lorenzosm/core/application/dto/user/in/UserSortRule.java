/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.core.domain.model.user.User;

public record UserSortRule(@Nonnull UserSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule<User> {

  public enum UserSortField implements SortField {
    LAST_NAME,
    CREATED_AT
  }
}
