/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.projectmanager.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.MapPersistenceExceptions;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.out.ResourceActionDto;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.ResourceActionMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.query.ResourceActionQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.ResourceActionEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.ResourceActionService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionRepository;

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
