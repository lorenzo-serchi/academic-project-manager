/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.FieldSortRule;

public record FaqSortRule(@Nonnull FaqSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule {

  public enum FaqSortField implements SortField {
    QUESTION,
    CREATED_AT,
  }
}
