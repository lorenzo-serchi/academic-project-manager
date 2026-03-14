/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.faq.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;

public interface FaqQueryRepository extends QueryRepository<Faq> {

  @Nonnull
  CursoredPage<FaqEntityDto> findAll(
      @Nonnull Query<Faq, FaqCursor> query, @Nullable Integer answerSummaryCutoff);
}
