/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.ResourceActionEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction;

public interface ResourceActionQueryRepository
    extends QueryRepository<ResourceAction, ResourceActionEntityDto, ResourceActionListQuery> {}
