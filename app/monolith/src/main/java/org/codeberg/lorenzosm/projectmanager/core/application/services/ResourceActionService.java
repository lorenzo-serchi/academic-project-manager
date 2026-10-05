/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.out.ResourceActionDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction;

public interface ResourceActionService extends ApplicationService<ResourceAction> {

  @Nonnull
  CursoredPageDto<ResourceActionDto> listResourceActions(@Nonnull ResourceActionListQuery query);
}
