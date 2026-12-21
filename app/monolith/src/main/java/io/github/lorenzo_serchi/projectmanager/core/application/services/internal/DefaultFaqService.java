/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToFaq;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.spaceOfTheLabelIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.FaqMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.FaqQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.LabelQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.FaqEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.FaqService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq.FaqLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label.LabelLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.FaqDomainService;

@Dependent
class DefaultFaqService extends AbstractApplicationService<Faq> implements FaqService {

  private final Clock clock;
  private final SpaceRepository spaceRepository;
  private final LabelRepository labelRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final FaqRepository faqRepository;
  private final FaqQueryRepository faqQueryRepository;
  private final FaqEventPublisher eventPublisher;
  private final FaqMapper faqMapper;
  private final FaqDomainService faqDomainService;

  @Inject
  DefaultFaqService(
      @Nonnull Clock clock,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull FaqRepository faqRepository,
      @Nonnull FaqQueryRepository faqQueryRepository,
      @Nonnull FaqEventPublisher eventPublisher,
      @Nonnull FaqMapper faqMapper,
      @Nonnull FaqDomainService faqDomainService) {
    super(faqRepository);
    this.clock = clock;
    this.spaceRepository = spaceRepository;
    this.labelRepository = labelRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.faqRepository = faqRepository;
    this.faqQueryRepository = faqQueryRepository;
    this.eventPublisher = eventPublisher;
    this.faqMapper = faqMapper;
    this.faqDomainService = faqDomainService;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull FaqDto createFaq(
      @Nonnull FaqCreationCommand creationCmd, @Nonnull FaqFetchOptions fetchOptions) {
    final Space space =
        spaceRepository
            .loadById(creationCmd.spaceId())
            .orElseThrow(() -> SpaceException.ofNotFound(creationCmd.spaceId()));
    final Set<Label> labels =
        labelRepository.loadAll(
            labelIdIsIn(creationCmd.labelIds()).and(spaceOfTheLabelIs(space)),
            Loading.with(LabelLoadableField.SPACE).build());

    final Faq faq =
        faqDomainService.createFaq(
            space,
            creationCmd.question(),
            creationCmd.answer(),
            creationCmd.drafted(),
            labels,
            clock.instant());

    eventPublisher.publish(faq.extractDomainEvents());

    return constructDto(faq, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull FaqDto updateFaq(
      @Nonnull FaqUpdateCommand updateCmd, @Nonnull FaqFetchOptions fetchOptions) {
    final Instant now = clock.instant();
    final Faq faq =
        faqRepository
            .loadById(updateCmd.faqId())
            .orElseThrow(() -> FaqException.ofNotFound(updateCmd.faqId()));

    final NonNullableUpdate<FaqQuestion> questionUpdate = updateCmd.question();
    if (questionUpdate != null) {
      faqDomainService.changeFaqQuestion(faq, questionUpdate.get(), now);
    }
    final NonNullableUpdate<FaqAnswer> answerUpdate = updateCmd.answer();
    if (answerUpdate != null) {
      faqDomainService.changeFaqAnswer(faq, answerUpdate.get(), now);
    }
    final NonNullableUpdate<Boolean> draftedStatusUpdate = updateCmd.drafted();
    if (draftedStatusUpdate != null) {
      faqDomainService.changeFaqDraftedStatus(faq, draftedStatusUpdate.get(), now);
    }

    eventPublisher.publish(faq.extractDomainEvents());

    return constructDto(faq, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void addLabelToFaq(@Nonnull FaqLabelAssignmentCommand labelAssignmentCmd) {
    final Faq faq =
        faqRepository
            .loadById(labelAssignmentCmd.faqId(), Loading.with(FaqLoadableField.SPACE).build())
            .orElseThrow(() -> FaqException.ofNotFound(labelAssignmentCmd.faqId()));
    final Label label =
        labelRepository
            .loadById(labelAssignmentCmd.labelId(), Loading.with(LabelLoadableField.SPACE).build())
            .orElseThrow(() -> LabelException.ofNotFound(labelAssignmentCmd.labelId()));
    faqDomainService.addLabelToFaq(faq, label, clock.instant());
    eventPublisher.publish(faq.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void removeLabelFromFaq(@Nonnull FaqLabelAssignmentCommand labelRemovalCmd) {
    final Faq faq =
        faqRepository
            .loadById(labelRemovalCmd.faqId(), Loading.with(FaqLoadableField.SPACE).build())
            .orElseThrow(() -> FaqException.ofNotFound(labelRemovalCmd.faqId()));
    final Label label =
        labelRepository
            .loadById(labelRemovalCmd.labelId(), Loading.with(LabelLoadableField.SPACE).build())
            .orElseThrow(() -> LabelException.ofNotFound(labelRemovalCmd.labelId()));
    faqDomainService.removeLabelFromFaq(faq, label, clock.instant());
    eventPublisher.publish(faq.extractDomainEvents());
  }

  @Override
  public void tombstoneFaq(@Nonnull FaqIdExt faqId) {
    final Faq faq =
        faqRepository
            .loadById(
                faqId,
                Loading.with(FaqLoadableField.SPACE).lockingWith(LockType.OPTIMISTIC).build())
            .orElseThrow(() -> FaqException.ofNotFound(faqId));
    faqDomainService.tombstoneFaq(faq, clock.instant());
    eventPublisher.publish(faq.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull FaqDto getFaq(@Nonnull FaqFetchQuery query) {
    final Faq faq = loadFaq(query.faqId(), query.fetchOptions());
    return constructDto(faq, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<FaqDto> listFaqs(@Nonnull FaqListQuery query) {
    final CursoredPage<FaqEntityDto> faqs = faqQueryRepository.findAll(query);
    return faqMapper.toAppPageDto(faqs, query.fieldsToInclude());
  }

  /**
   * Loads the FAQ alongside its space.
   *
   * @see #constructDto(Faq, FaqFetchOptions)
   */
  private @Nonnull Faq loadFaq(@Nonnull FaqIdExt faqId, @Nonnull FaqFetchOptions fetchOptions) {
    return faqRepository.loadById(faqId).orElseThrow(() -> FaqException.ofNotFound(faqId));
  }

  /**
   * Constructs a {@code FaqDto} from the provided {@code faq} and {@code fetchOptions}
   *
   * <p><strong>Performance note</strong>: the {@code faq} is expected to be loaded with its {@code
   * space}.
   *
   * @see #loadFaq(FaqIdExt, FaqFetchOptions)
   */
  private @Nonnull FaqDto constructDto(@Nonnull Faq faq, @Nonnull FaqFetchOptions fetchOptions) {
    // optionally find the FAQ labels
    final CursoredPage<LabelEntityDto> faqLabels =
        fetchOptions.fieldsToInclude().contains(FaqFetchOptionalField.LABELS)
            ? labelQueryRepository.findAll(
                LabelListQuery.newBuilder(clock.instant())
                    .filterBy(labelIsAssignedToFaq(faq))
                    .sortBy(fetchOptions.labelsSortRules())
                    .limit(fetchOptions.labelsLimit())
                    .build())
            : null;

    // optionally compute the FAQ capabilities
    final FaqCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(FaqFetchOptionalField.CAPABILITIES)
            ? getDomainCapabilities(faq)
            : null;

    return faqMapper.toAppDto(faq, faqLabels, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  private @Nonnull FaqCapabilities<DomainCapability> getDomainCapabilities(@Nonnull Faq faq) {
    return new FaqCapabilities<>(
        faqDomainService.canChangeFaqQuestion(faq),
        faqDomainService.canChangeFaqAnswer(faq),
        faqDomainService.canDraft(faq),
        faqDomainService.canUnDraft(faq),
        faqDomainService.canAddLabelsToFaq(faq),
        faqDomainService.canRemoveLabelsFromFaq(faq),
        faqDomainService.canTombstoneFaq(faq));
  }
}
