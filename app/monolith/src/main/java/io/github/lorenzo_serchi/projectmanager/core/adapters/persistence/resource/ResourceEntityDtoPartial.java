/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.SpaceMemberEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.FolderType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;

public record ResourceEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull ResourceIdExt resourceId,
    @Nonnull Boolean folder,
    @Nullable FolderType folderType,
    @Nonnull ResourceName name,
    @Nonnull String fullPath,
    @Nullable String mediaType,
    @Nonnull Integer size,
    @Nonnull Instant createdAt,
    @Nonnull Byte childrenCount,
    @Nullable Instant deletedAt,
    @Nullable Instant archivedAt,
    // optional fields
    @Nullable SpaceMemberEntityDtoPartial creator,
    @Nullable AssignmentIdExt assignmentId,
    @Nullable AssignmentScore assignmentScore,
    @Nullable TaskTitle taskTitle,
    @Nullable ResourceIdExt parentFolderId)
    implements EntityDto {

  /** Creates a {@code ResourceEntityDto} with non-optional fields set. */
  public @Nonnull ResourceEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates a {@code ResourceEntityDto.Builder} with non-optional fields set. */
  public @Nonnull ResourceEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  private @Nonnull ResourceEntityDto.Builder doToCompleteDtoBuilder() {
    return ResourceEntityDto.newBuilder()
        .id(id)
        .resourceId(resourceId)
        .folder(folder)
        .folderType(folderType)
        .name(name)
        .fullPath(fullPath)
        .mediaType(mediaType)
        .size(size)
        .createdAt(createdAt)
        .childrenCount(childrenCount)
        .deletedAt(deletedAt)
        .archivedAt(archivedAt);
  }
}
