/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resourcecomment;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.SpaceMemberEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceCommentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;

public record ResourceCommentEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull ResourceCommentIdExt commentId,
    @Nonnull ResourceCommentText text,
    @Nonnull Instant createdAt,
    @Nonnull Instant modifiedAt,
    @Nonnull SpaceMemberEntityDtoPartial creator)
    implements EntityDto {

  /** Creates a {@code ResourceCommentEntityDto} with non-optional fields set. */
  public @Nonnull ResourceCommentEntityDto toSummaryDto(
      @Nonnull
          Function<SpaceMemberEntityDtoPartial, SpaceMemberEntityDto> toCompleteSpaceMemberMapper) {
    return doToCompleteDtoBuilder(toCompleteSpaceMemberMapper).build();
  }

  /** Creates a {@code ResourceCommentEntityDto.Builder} with non-optional fields set. */
  public @Nonnull ResourceCommentEntityDto.Builder toCompleteDtoBuilder(
      @Nonnull
          Function<SpaceMemberEntityDtoPartial, SpaceMemberEntityDto> toCompleteSpaceMemberMapper) {
    return doToCompleteDtoBuilder(toCompleteSpaceMemberMapper);
  }

  private @Nonnull ResourceCommentEntityDto.Builder doToCompleteDtoBuilder(
      @Nonnull
          Function<SpaceMemberEntityDtoPartial, SpaceMemberEntityDto> toCompleteSpaceMemberMapper) {
    return ResourceCommentEntityDto.newBuilder()
        .id(id)
        .commentId(commentId)
        .text(text)
        .createdAt(createdAt)
        .modifiedAt(modifiedAt)
        .creator(toCompleteSpaceMemberMapper.apply(creator));
  }
}
