/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.request.in.GetRequestQuery;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;

public interface RequestService extends ApplicationService<Request> {

  @Nonnull
  RequestDto createRequest(@Nonnull CreateRequestCmd createCommand);

  @Nonnull
  CursoredPageDto<RequestDto> listRequests(@Nonnull Query<Request, RequestCursor> query);

  @Nonnull
  RequestDto getRequest(@Nonnull GetRequestQuery query);

  @Nonnull
  RequestDto reviewRequest(@Nonnull ReviewRequestCmd reviewRequestCmd);
}
