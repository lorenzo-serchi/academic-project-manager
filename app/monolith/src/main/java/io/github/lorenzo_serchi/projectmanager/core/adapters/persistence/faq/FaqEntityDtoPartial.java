/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.FaqEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public record FaqEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull FaqIdExt faqId,
    @Nonnull FaqQuestion question,
    @Nonnull String answerSummary,
    @Nonnull Boolean drafted,
    @Nonnull Instant createdAt,
    @Nonnull Instant modifiedAt,
    @Nonnull SpaceIdExt spaceId)
    implements EntityDto {

  /** Creates a {@code FaqEntityDto.Builder} with non-optional fields set. */
  public @Nonnull FaqEntityDto.Builder toCompleteDtoBuilder() {
    return FaqEntityDto.newBuilder()
        .id(id)
        .faqId(faqId)
        .question(question)
        .answerSummary(answerSummary)
        .drafted(drafted)
        .createdAt(createdAt)
        .modifiedAt(modifiedAt)
        .spaceId(spaceId);
  }
}
