/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public record SpaceMemberSortRule(
    @Nonnull SpaceMemberSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<SpaceMember> {

  public enum SpaceMemberSortField implements SortField  {
    LAST_NAME,
    JOINED_AT,
  }
}
