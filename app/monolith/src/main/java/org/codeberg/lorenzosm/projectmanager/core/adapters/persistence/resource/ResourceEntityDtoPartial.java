/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember.SpaceMemberEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.ResourceEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.FolderType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskTitle;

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
