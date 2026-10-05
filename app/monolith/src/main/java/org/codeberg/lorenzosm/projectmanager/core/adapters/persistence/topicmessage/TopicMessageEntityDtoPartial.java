/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.topicmessage;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.function.Function;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember.SpaceMemberEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageText;

public record TopicMessageEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull TopicMessageIdExt messageId,
    @Nonnull TopicMessageText text,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull SpaceMemberEntityDtoPartial creator,
    @Nullable TopicMessageIdExt parentMessageId,
    @Nonnull Byte replyCount)
    implements EntityDto {

  /** Creates a {@code TopicMessageEntityDto} with non-optional fields set. */
  public @Nonnull TopicMessageEntityDto toSummaryDto(
      @Nonnull
          Function<SpaceMemberEntityDtoPartial, SpaceMemberEntityDto> toCompleteSpaceMemberMapper) {
    return doToCompleteDtoBuilder(toCompleteSpaceMemberMapper).build();
  }

  /** Creates a {@code TopicMessageEntityDto.Builder} with non-optional fields set. */
  public @Nonnull TopicMessageEntityDto.Builder toCompleteDtoBuilder(
      @Nonnull
          Function<SpaceMemberEntityDtoPartial, SpaceMemberEntityDto> toCompleteSpaceMemberMapper) {
    return doToCompleteDtoBuilder(toCompleteSpaceMemberMapper);
  }

  private @Nonnull TopicMessageEntityDto.Builder doToCompleteDtoBuilder(
      @Nonnull
          Function<SpaceMemberEntityDtoPartial, SpaceMemberEntityDto> toCompleteSpaceMemberMapper) {
    return TopicMessageEntityDto.newBuilder()
        .id(id)
        .messageId(messageId)
        .text(text)
        .createdAt(createdAt)
        .modifiedAt(modifiedAt)
        .creator(toCompleteSpaceMemberMapper.apply(creator))
        .parentMessageId(parentMessageId)
        .replyCount(replyCount);
  }
}
