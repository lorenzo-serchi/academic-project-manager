/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.user.UserEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceRole;

public record SpaceMemberEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull SpaceMemberIdExt spaceMemberId,
    @Nonnull SpaceRole role,
    @Nonnull Instant joinedAt,
    @Nonnull SpaceMemberStatus status,
    @Nullable Instant leftAt,
    @Nullable Integer activeAdvisoriesLimit,
    @Nullable Integer activeAdvisoriesCount,
    // optional fields
    @Nullable UserEntityDtoPartial user,
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceMemberAbout about)
    implements EntityDto {

  /** Creates a {@code SpaceMemberEntityDto} with non-optional fields set. */
  public @Nonnull SpaceMemberEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates a {@code SpaceMemberEntityDto.Builder} with non-optional fields set. */
  public @Nonnull SpaceMemberEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  private @Nonnull SpaceMemberEntityDto.Builder doToCompleteDtoBuilder() {
    return SpaceMemberEntityDto.newBuilder()
        .id(id)
        .spaceMemberId(spaceMemberId)
        .spaceId(spaceId)
        .role(role)
        .status(status)
        .joinedAt(joinedAt)
        .leftAt(leftAt)
        .activeAdvisoriesLimit(activeAdvisoriesLimit)
        .activeAdvisoriesCount(activeAdvisoriesCount);
  }
}
