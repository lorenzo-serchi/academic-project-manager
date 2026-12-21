/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;

public interface QueryRepository<
    E extends BaseEntity<?>,
    D extends EntityDto,
    Q extends ListQuery<E, ? extends ListOptionalField, ? extends BaseCursor<?>>> {

  /** Maximum number of items allowed in a page */
  int MAX_LIMIT = 50;

  /** Default maximum number of items in a page */
  int DEFAULT_LIMIT = 20;

  /** Default maximum number of words of a headline for it to be included. */
  int DEFAULT_HEADLINE_MAX_WORDS = 35;

  /** Default minimum number of words of a headline for it to be included. */
  int DEFAULT_HEADLINE_MIN_WORDS = 15;

  /** Default length of words to drop at the start/end of a headline. */
  int DEFAULT_HEADLINE_SHORT_WORD = 3;

  /** Default behavior on whether to use the whole text as a headline. */
  boolean DEFAULT_HEADLINE_HIGHLIGHT_ALL = false;

  /**
   * Default maximum number of fragments to display. Here it is set to 0, so non-fragment-based
   * generation is used.
   */
  int DEFAULT_HEADLINE_MAX_FRAGMENTS = 0;

  /** Default direction to fetch the next page */
  CursorDirection DEFAULT_CURSOR_DIRECTION = CursorDirection.NEXT;

  @Nonnull
  CursoredPage<D> findAll(@Nonnull Q query);
}
