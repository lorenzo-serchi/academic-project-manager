/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceComment.ResourceCommentLoadableField;

public interface ResourceCommentRepository
    extends Repository<ResourceComment, ResourceCommentIdExt, ResourceCommentLoadableField> {}
