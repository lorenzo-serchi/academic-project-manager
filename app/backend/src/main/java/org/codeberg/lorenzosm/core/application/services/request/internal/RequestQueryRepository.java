/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;

public interface RequestQueryRepository extends QueryRepository<Request> {

  @Nonnull
  CursoredPage<RequestEntityDto> findAll(@Nonnull Query<Request, RequestCursor> query);
}
