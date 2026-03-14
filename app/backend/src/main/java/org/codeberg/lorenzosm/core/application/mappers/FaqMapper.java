/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqDto;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqSummaryDto;
import org.codeberg.lorenzosm.core.application.services.faq.internal.FaqEntityDto;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

@Dependent
public class FaqMapper extends AbstractMapperImpl<FaqEntityDto, FaqSummaryDto> {

  private final LabelMapper labelMapper;

  @Inject
  FaqMapper(@Nonnull CursorMapper<Faq, FaqCursor> cursorMapper, @Nonnull LabelMapper labelMapper) {
    super(cursorMapper);
    this.labelMapper = labelMapper;
  }

  public @Nonnull FaqDto toAppDto(
      @Nonnull Faq faq, @Nonnull SpaceId spaceId, @Nonnull Set<Label> labels) {
    return FaqDto.newBuilder()
        .id(faq.getFaqId().asString())
        .spaceId(spaceId.asString())
        .question(faq.getQuestion().getText())
        .answer(faq.getAnswer().getText())
        .drafted(faq.isDrafted())
        .createdAt(faq.getCreatedAt())
        .modifiedAt(faq.getModifiedAt())
        .labels(labels.stream().map(labelMapper::toSummaryAppDto).collect(Collectors.toSet()))
        .build();
  }

  @Override
  public @Nonnull FaqSummaryDto toListableAppDto(@Nonnull FaqEntityDto faqEntityDto) {
    return FaqSummaryDto.newBuilder()
        .id(faqEntityDto.faqId().asString())
        .question(faqEntityDto.question().getText())
        .answerSummary(faqEntityDto.answerSummary())
        .drafted(faqEntityDto.drafted())
        .modifiedAt(faqEntityDto.modifiedAt())
        .labels(
            faqEntityDto.labels().stream()
                .map(labelMapper::toListableAppDto)
                .collect(Collectors.toSet()))
        .build();
  }
}
