/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.faq.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.transaction.Transactional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.faq.in.AddLabelToFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.dto.faq.in.GetFaqQuery;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqDto;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.FaqMapper;
import org.codeberg.lorenzosm.core.application.mappers.LabelMapper;
import org.codeberg.lorenzosm.core.application.services.faq.FaqService;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqFactory;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqRepository;
import org.codeberg.lorenzosm.core.domain.model.faq.exceptions.FaqNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.services.FaqDomainService;

@Dependent
class DefaultFaqService extends AbstractApplicationService<Faq> implements FaqService {

  private final SpaceRepository spaceRepository;
  private final LabelRepository labelRepository;
  private final FaqRepository faqRepository;
  private final FaqQueryRepository faqQueryRepository;
  private final FaqMapper faqMapper;
  private final FaqDomainService faqDomainService;
  private final LabelMapper labelMapper;

  DefaultFaqService(
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull FaqRepository faqRepository,
      @Nonnull FaqQueryRepository faqQueryRepository,
      @Nonnull FaqMapper faqMapper,
      @Nonnull FaqDomainService faqDomainService,
      @Nonnull LabelMapper labelMapper) {
    super(faqQueryRepository);
    this.spaceRepository = spaceRepository;
    this.labelRepository = labelRepository;
    this.faqRepository = faqRepository;
    this.faqQueryRepository = faqQueryRepository;
    this.faqMapper = faqMapper;
    this.faqDomainService = faqDomainService;
    this.labelMapper = labelMapper;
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

    faqRepository.add(faq);

    return faqMapper.toAppDto(faq, space.getSpaceId(), labels);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull FaqDto getFaq(@Nonnull GetFaqQuery query) {
    final Faq faq =
        faqRepository
            .findById(query.faqId(), LoadStrategy.LOAD_WITH_SPACE_AND_LABELS)
            .orElseThrow(() -> new FaqNotFoundException(query.faqId()));
    return faqMapper.toAppDto(faq, faq.getSpace().getSpaceId(), faq.getLabels());
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<FaqSummaryDto> listFaqs(@Nonnull Query<Faq, FaqCursor> query) {
    final CursoredPage<FaqEntityDto> faqs =
        faqQueryRepository.findAll(query, FaqSummaryDto.ANSWER_SUMMARY_CUTOFF);
    return faqMapper.toListableAppDtos(faqs);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull Set<LabelSummaryDto> addLabelToFaq(@Nonnull AddLabelToFaqCommand command) {
    final Faq faq =
        faqRepository
            .findById(command.faqId(), LoadStrategy.LOAD_WITH_SPACE)
            .orElseThrow(() -> new FaqNotFoundException(command.faqId()));
    final Label label =
        labelRepository
            .findById(command.labelId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new LabelNotFoundException(command.labelId()));

    faqDomainService.addLabel(faq, label);

    return faq.getLabels().stream().map(labelMapper::toSummaryAppDto).collect(Collectors.toSet());
  }
}
