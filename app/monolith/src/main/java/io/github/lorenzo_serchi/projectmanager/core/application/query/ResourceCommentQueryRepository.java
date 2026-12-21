/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceCommentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;

public interface ResourceCommentQueryRepository
    extends QueryRepository<ResourceComment, ResourceCommentEntityDto, ResourceCommentListQuery> {}
