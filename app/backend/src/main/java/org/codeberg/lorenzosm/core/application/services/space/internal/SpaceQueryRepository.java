/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.space.internal;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

public interface SpaceQueryRepository extends QueryRepository<Space> {

  @Nonnull
  CursoredPage<SpaceEntityDto> findAll(
      @Nonnull Query<Space, SpaceCursor> query,
      int descriptionSummaryHeadlineMaxWords,
      int descriptionSummaryCutoff);
}
