/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;

public interface RequestService extends ApplicationService<Request> {

  @Nonnull
  RequestDto createRequest(
      @Nonnull RequestCreationCmd creationCmd, @Nonnull RequestFetchOptions fetchOptions);

  @Nonnull
  RequestDto reviewRequest(
      @Nonnull RequestReviewCmd requestReviewCmd, @Nonnull RequestFetchOptions fetchOptions);

  @Nonnull
  CursoredPageDto<RequestDto> listRequests(@Nonnull RequestListQuery query);

  @Nonnull
  RequestDto getRequest(@Nonnull RequestFetchQuery query);
}
