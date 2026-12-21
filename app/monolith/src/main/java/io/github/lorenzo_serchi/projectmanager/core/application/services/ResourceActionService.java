/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out.ResourceActionDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;

public interface ResourceActionService extends ApplicationService<ResourceAction> {

  @Nonnull
  CursoredPageDto<ResourceActionDto> listResourceActions(@Nonnull ResourceActionListQuery query);
}
