/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out.ResourceActionDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceActionEntityDto;

@ApplicationScoped
public class ResourceActionMapper {

  private final ResourceActionTypeMapper actionTypeMapper;
  private final PageMapper pageMapper;

  @Inject
  ResourceActionMapper(
      @Nonnull ResourceActionTypeMapper actionTypeMapper, @Nonnull PageMapper pageMapper) {
    this.actionTypeMapper = actionTypeMapper;
    this.pageMapper = pageMapper;
  }

  public @Nonnull CursoredPageDto<ResourceActionDto> toAppPageDto(
      @Nonnull CursoredPage<ResourceActionEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::doToAppDto);
  }

  public @Nonnull ResourceActionDto toAppDto(@Nonnull ResourceActionEntityDto entityDto) {
    return doToAppDto(entityDto);
  }

  private @Nonnull ResourceActionDto doToAppDto(@Nonnull ResourceActionEntityDto entityDto) {
    return ResourceActionDto.newBuilder()
        .id(entityDto.actionId().toString())
        .type(actionTypeMapper.toDto(entityDto.type()))
        .resourceId(entityDto.resourceId().toString())
        .oldParentId(entityDto.oldParentId() != null ? entityDto.oldParentId().toString() : null)
        .oldName(entityDto.oldName() != null ? entityDto.oldName().getText() : null)
        .newParentId(entityDto.newParentId() != null ? entityDto.newParentId().toString() : null)
        .newName(entityDto.newName() != null ? entityDto.newName().getText() : null)
        .actorUserId(entityDto.actorUserId().toString())
        .timestamp(entityDto.timestamp())
        .build();
  }
}
