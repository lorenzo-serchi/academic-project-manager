/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.label.Label;

public record LabelSortRule(
    @Nonnull LabelSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Label> {

  public enum LabelSortField implements SortField {
    NAME,
    CREATED_AT,
  }
}
