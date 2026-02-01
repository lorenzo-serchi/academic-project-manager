/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.faq.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.transaction.Transactional;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqDto;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.FaqMapper;
import org.codeberg.lorenzosm.core.application.services.faq.FaqService;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqFactory;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;

@Dependent
class DefaultFaqService extends AbstractApplicationService<Faq> implements FaqService {

  private final SpaceRepository spaceRepository;
  private final LabelRepository labelRepository;
  private final FaqQueryRepository faqQueryRepository;
  private final FaqMapper faqMapper;

  DefaultFaqService(
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull FaqQueryRepository faqQueryRepository,
      @Nonnull FaqMapper faqMapper) {
    super(faqQueryRepository);
    this.spaceRepository = spaceRepository;
    this.labelRepository = labelRepository;
    this.faqQueryRepository = faqQueryRepository;
    this.faqMapper = faqMapper;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull FaqDto createFaq(@Nonnull CreateFaqCommand createCommand) {
    final Space space =
        spaceRepository
            .findById(createCommand.spaceId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(createCommand.spaceId()));

    final Set<Label> labels =
        labelRepository.findByIdsInSpace(
            createCommand.labelIds(), space.getSpaceId(), NoLoadStrategy.instance());

    final Faq faq =
        FaqFactory.initializeFaq(createCommand.question(), createCommand.answer(), space)
            .drafted(createCommand.drafted())
            .labels(labels)
            .build();

    return faqMapper.toAppDto(faq, space.getSpaceId(), labels);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<FaqSummaryDto> listFaqs(@Nonnull Query<Faq> query) {
    final CursoredPage<FaqEntityDto> faqs =
        faqQueryRepository.findAll(query, FaqSummaryDto.ANSWER_SUMMARY_CUTOFF);
    return faqMapper.toListableAppDtos(faqs);
  }
}
