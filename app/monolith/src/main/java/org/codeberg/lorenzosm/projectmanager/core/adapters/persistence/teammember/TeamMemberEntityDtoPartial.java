/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.teammember;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.function.Function;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.user.UserEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.UserEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public record TeamMemberEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull TeamMemberIdExt teamMemberId,
    @Nonnull UserEntityDtoPartial user,
    @Nonnull Boolean leader,
    @Nonnull Boolean publishingConsent,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable TeamIdExt teamId)
    implements EntityDto {

  /** Creates a {@code TeamMemberEntityDto} with non-optional fields set. */
  public @Nonnull TeamMemberEntityDto toSummaryDto(
      @Nonnull Function<UserEntityDtoPartial, UserEntityDto> toCompleteUserMapper) {
    return doToCompleteDtoBuilder(toCompleteUserMapper).build();
  }

  /** Creates a {@code TeamMemberEntityDto.Builder} with non-optional fields set. */
  public @Nonnull TeamMemberEntityDto.Builder toCompleteDtoBuilder(
      @Nonnull Function<UserEntityDtoPartial, UserEntityDto> toCompleteUserMapper) {
    return doToCompleteDtoBuilder(toCompleteUserMapper);
  }

  private @Nonnull TeamMemberEntityDto.Builder doToCompleteDtoBuilder(
      @Nonnull Function<UserEntityDtoPartial, UserEntityDto> toCompleteUserMapper) {
    return TeamMemberEntityDto.newBuilder()
        .id(id)
        .teamMemberId(teamMemberId)
        .user(toCompleteUserMapper.apply(user))
        .leader(leader)
        .publishingConsent(publishingConsent)
        .createdAt(createdAt);
  }
}
