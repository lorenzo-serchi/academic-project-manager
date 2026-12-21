/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topic;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.SpaceMemberEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;

public record TopicEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull TopicIdExt topicId,
    @Nonnull TopicTitle title,
    @Nonnull String bodySummary,
    @Nonnull TopicUrgency urgency,
    @Nonnull Boolean locked,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull Instant lastActiveAt,
    @Nonnull Integer messagesCount,
    // optional fields
    @Nullable SpaceMemberEntityDtoPartial creator)
    implements EntityDto {

  /** Creates a {@code TopicEntityDto} with non-optional fields set. */
  public @Nonnull TopicEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates a {@code TopicEntityDto.Builder} with non-optional fields set. */
  public @Nonnull TopicEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  private @Nonnull TopicEntityDto.Builder doToCompleteDtoBuilder() {
    return TopicEntityDto.newBuilder()
        .id(id)
        .topicId(topicId)
        .title(title)
        .bodySummary(bodySummary)
        .urgency(urgency)
        .locked(locked)
        .createdAt(createdAt)
        .modifiedAt(modifiedAt)
        .lastActiveAt(lastActiveAt)
        .messagesCount(messagesCount);
  }
}
