/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.EntityPart;
import java.io.IOException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.CreateResourceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.ResourceMetaDto;
import org.codeberg.lorenzosm.core.application.dto.resource.in.CreateResourceCommand;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourcePath;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
class ResourceRequestMapper {

  @Nonnull
  CreateResourceCommand toCommand(
      @Nonnull CreateResourceRequest request, @Nonnull UserId userId) {
    final var createResourceCommand = CreateResourceCommand.newBuilder().creatorId(userId);

    // read meta-information
    final ResourceMetaDto metaDto;
    try {
      metaDto = request.meta().getContent(ResourceMetaDto.class);
    } catch (IOException e) {
      throw new BadRequestException();
    }
    createResourceCommand
        .name(ResourceName.of(metaDto.name()))
        .path(ResourcePath.of(metaDto.path()));

    // read the task identifier
    final TaskId taskId;
    try {
      taskId = TaskId.of(metaDto.taskId());
    } catch (InvalidEntityIdException e) {
      throw new TaskNotFoundException(metaDto.taskId());
    }
    createResourceCommand.taskId(taskId);

    // FIXME: [performance] stream to DB instead.
    // read the data
    final EntityPart ep = request.data();
    if (ep != null) {
      final ResourceData resourceData;
      try {
        final byte[] bytes = request.data().getContent().readAllBytes();
        resourceData = ResourceData.of(bytes, request.data().getMediaType().toString());
      } catch (IOException e) {
        throw new BadRequestException();
      }
      createResourceCommand.data(resourceData);
    }

    return createResourceCommand.build();
  }
}
