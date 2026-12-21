/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out.ResourceActionDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.ResourceActionMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.ResourceActionQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceActionEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceActionService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionRepository;

@Dependent
public class DefaultResourceActionService extends AbstractApplicationService<ResourceAction>
    implements ResourceActionService {

  private final ResourceActionQueryRepository actionQueryRepository;
  private final ResourceActionMapper actionMapper;

  @Inject
  DefaultResourceActionService(
      @Nonnull ResourceActionQueryRepository actionQueryRepository,
      @Nonnull ResourceActionRepository actionRepository,
      @Nonnull ResourceActionMapper actionMapper) {
    super(actionRepository);
    this.actionQueryRepository = actionQueryRepository;
    this.actionMapper = actionMapper;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<ResourceActionDto> listResourceActions(
      @Nonnull ResourceActionListQuery query) {
    final CursoredPage<ResourceActionEntityDto> actions = actionQueryRepository.findAll(query);
    return actionMapper.toAppPageDto(actions);
  }
}
