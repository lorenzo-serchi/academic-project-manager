/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceActionEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;

public interface ResourceActionQueryRepository
    extends QueryRepository<ResourceAction, ResourceActionEntityDto, ResourceActionListQuery> {}
