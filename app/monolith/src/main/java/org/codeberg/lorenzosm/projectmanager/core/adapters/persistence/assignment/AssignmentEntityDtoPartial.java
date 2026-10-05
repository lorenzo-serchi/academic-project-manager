/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignment;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.team.TeamEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.AssignmentEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TaskEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceName;

public record AssignmentEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull AssignmentIdExt assignmentId,
    @Nonnull AssignmentProgress progress,
    @Nonnull Instant endedAt,
    @Nullable AssignmentScore score,
    @Nonnull AssignmentStatus status,
    @Nonnull Instant lastActiveAt,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceName spaceName,
    @Nullable TeamEntityDtoPartial team,
    @Nullable TaskEntityDto task)
    implements EntityDto {

  /** Creates an {@code AssignmentEntityDto} with non-optional fields set. */
  public @Nonnull AssignmentEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates an {@code AssignmentEntityDto.Builder} with non-optional fields set. */
  public @Nonnull AssignmentEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  private @Nonnull AssignmentEntityDto.Builder doToCompleteDtoBuilder() {
    return AssignmentEntityDto.newBuilder()
        .id(id)
        .assignmentId(assignmentId)
        .progress(progress)
        .endedAt(endedAt)
        .score(score)
        .status(status)
        .lastActiveAt(lastActiveAt)
        .createdAt(createdAt);
  }
}
