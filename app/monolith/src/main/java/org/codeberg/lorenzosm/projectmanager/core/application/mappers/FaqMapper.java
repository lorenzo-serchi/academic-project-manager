/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.mappers.PageMapper;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.out.FaqCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.out.FaqDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.out.FaqDto.Builder;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.FaqEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.LabelEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;

@ApplicationScoped
public class FaqMapper {

  private final LabelMapper labelMapper;
  private final PageMapper pageMapper;

  @Inject
  FaqMapper(@Nonnull LabelMapper labelMapper, @Nonnull PageMapper pageMapper) {
    this.labelMapper = labelMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code faq} to a {@code FaqDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the {@code faq} is expected to be loaded with its {@code
   * space}.
   */
  public @Nonnull FaqDto toAppDto(
      @Nonnull Faq faq,
      @Nullable CursoredPage<LabelEntityDto> labels,
      @Nullable FaqCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<FaqFetchOptionalField> fieldsToInclude) {
    final var faqDto = toAppDtoBuilder(faq);
    for (FaqFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case LABELS ->
                faqDto.labels(labelMapper.toSummaryAppPageDto(Objects.requireNonNull(labels)));
            case CAPABILITIES ->
                faqDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return faqDto.build();
  }

  public @Nonnull CursoredPageDto<FaqDto> toAppPageDto(
      @Nonnull CursoredPage<FaqEntityDto> entityDtos,
      @Nonnull Set<FaqListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> toAppDto(entityDto, fieldsToInclude));
  }

  public @Nonnull FaqDto toAppDtoSummary(@Nonnull FaqEntityDto entityDto) {
    return toAppDtoBuilder(entityDto).build();
  }

  private @Nonnull FaqDto toAppDto(
      @Nonnull FaqEntityDto entityDto, @Nonnull Set<FaqListOptionalField> fieldsToInclude) {
    final var faqDto = toAppDtoBuilder(entityDto);
    for (FaqListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case LABELS ->
                faqDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(entityDto.labels())));
          };
    }
    return faqDto.build();
  }

  /**
   * Map the provided {@code faq} to a {@code FaqDto.Builder} with non-optional fields set.
   *
   * <p><strong>Performance note</strong>: the {@code faq} is expected to be loaded with its {@code
   * space}.
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull Faq faq) {
    return FaqDto.newBuilder()
        .id(faq.getFaqId().toString())
        .spaceId(faq.getSpace().getSpaceId().toString())
        .question(faq.getQuestion().getText())
        .answer(faq.getAnswer().getText())
        .drafted(faq.isDrafted())
        .createdAt(faq.getCreatedAt())
        .modifiedAt(faq.getModifiedAt());
  }

  /**
   * Map the provided {@code entityDto} to a {@code FaqDto.Builder} with non-optional fields set.
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull FaqEntityDto entityDto) {
    return FaqDto.newBuilder()
        .id(entityDto.faqId().toString())
        .question(entityDto.question().getText())
        .answer(entityDto.answerSummary())
        .drafted(entityDto.drafted())
        .createdAt(entityDto.createdAt())
        .modifiedAt(entityDto.modifiedAt())
        .spaceId(entityDto.spaceId().toString());
  }
}
