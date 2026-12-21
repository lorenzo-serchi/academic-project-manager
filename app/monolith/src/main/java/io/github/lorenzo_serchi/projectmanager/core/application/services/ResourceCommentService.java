/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.ResourceCommentCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public interface ResourceCommentService extends ApplicationService<ResourceComment> {

  @Nonnull
  ResourceCommentDto createComment(
      @Nonnull ResourceCommentCreationCommand creationCmd,
      @Nonnull ResourceCommentFetchOptions fetchOptions);

  @Nonnull
  ResourceCommentDto updateComment(
      @Nonnull ResourceCommentUpdateCommand updateCmd,
      @Nonnull ResourceCommentFetchOptions fetchOptions);

  void tombstoneComment(@Nonnull ResourceCommentIdExt commentId);

  @Nonnull
  ResourceCommentDto getComment(@Nonnull ResourceCommentFetchQuery query);

  @Nonnull
  CursoredPageDto<ResourceCommentDto> listComments(@Nonnull ResourceCommentListQuery query);

  @Nonnull
  ResourceCommentCapabilities<DomainCapability> getCapabilities(
      @Nonnull ResourceCommentIdExt commentId, @Nullable UserIdExt userId);

  @Nonnull
  Map<ResourceCommentIdExt, ResourceCommentCapabilities<DomainCapability>> getCapabilities(
      @Nonnull Set<ResourceCommentIdExt> commentIds, @Nullable UserIdExt userId);
}
