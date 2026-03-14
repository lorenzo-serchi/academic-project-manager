/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.core.domain.model.label.Label;

public record LabelSortRule(@Nonnull LabelSortField sortField, @Nonnull SortDirection sortDirection)
    implements FieldSortRule<Label> {

  public enum LabelSortField implements SortField {
    NAME,
    CREATED_AT,
  }
}
