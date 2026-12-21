/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;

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
