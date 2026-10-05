/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.ResourceCommentEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceComment;

public interface ResourceCommentQueryRepository
    extends QueryRepository<ResourceComment, ResourceCommentEntityDto, ResourceCommentListQuery> {}
