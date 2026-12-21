/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record TeamMemberSortRule(
    @Nonnull TeamMemberSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum TeamMemberSortField implements SortField {
    JOINED_AT,
  }
}
