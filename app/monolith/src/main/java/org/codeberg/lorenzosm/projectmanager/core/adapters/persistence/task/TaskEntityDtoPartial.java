/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignment.AssignmentEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember.SpaceMemberEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TaskEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskTitle;

public record TaskEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull TaskIdExt taskId,
    @Nonnull TaskTitle title,
    @Nonnull String statementSummary,
    @Nonnull TaskStatus status,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull Short pendingRequestsCount,
    // optional fields
    @Nullable SpaceMemberEntityDtoPartial creator,
    @Nullable AssignmentEntityDtoPartial assignment,
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceName spaceName)
    implements EntityDto {

  public @Nonnull TaskEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates a {@code TaskEntityDto.Builder} with non-optional fields set. */
  public @Nonnull TaskEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  private @Nonnull TaskEntityDto.Builder doToCompleteDtoBuilder() {
    return TaskEntityDto.newBuilder()
        .id(id)
        .taskId(taskId)
        .title(title)
        .statementSummary(statementSummary)
        .status(status)
        .createdAt(createdAt)
        .modifiedAt(modifiedAt)
        .pendingRequestsCount(pendingRequestsCount);
  }
}
