/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignment.AssignmentEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TeamEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.UserEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public record TeamEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull TeamIdExt teamId,
    @Nonnull UserIdExt leaderUserId,
    @Nonnull Byte membersCount,
    @Nonnull TeamStatus status,
    @Nullable Instant verifiedAt,
    @Nonnull Boolean discoverable,
    @Nonnull Instant createdAt,
    @Nonnull Instant lastActiveAt,
    // optional fields
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceName spaceName,
    @Nullable AssignmentEntityDtoPartial assignmentPartial)
    implements EntityDto {

  public @Nonnull TeamEntityDto.Builder toCompleteDtoBuilder(@Nonnull UserEntityDto leaderUser) {
    return TeamEntityDto.newBuilder()
        .id(id)
        .teamId(teamId)
        .leader(leaderUser)
        .membersCount(membersCount)
        .status(status)
        .verifiedAt(verifiedAt)
        .discoverable(discoverable)
        .createdAt(createdAt)
        .lastActiveAt(lastActiveAt);
  }
}
