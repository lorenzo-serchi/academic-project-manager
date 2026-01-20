/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.domain.model.request.Request;

public record RequestSortRule(
    @Nonnull RequestSortField sortField, @Nonnull SortDirection sortDirection)
    implements SingletonSortRule<Request> {

  public enum RequestSortField implements SortField {
    CREATED_AT,
  }
}
