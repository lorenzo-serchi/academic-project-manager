/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq;

import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.faqDraftedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.spaceOfFaqHasId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.AddLabelToFaqRequest;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.CreateFaqRequest;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.FaqSortRuleDto.FaqSortFieldDto;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.GetFaqRequest;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.ListFaqsRequest;
import org.codeberg.lorenzosm.core.application.dto.faq.in.AddLabelToFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSortRule;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSortRule.FaqSortField;
import org.codeberg.lorenzosm.core.application.dto.faq.in.GetFaqQuery;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqAnswer;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.codeberg.lorenzosm.core.domain.model.faq.exceptions.FaqNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;

@Dependent
class FaqRequestMapper {

  private final PaginationRequestMapper<Faq, FaqCursor> paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final IdMapper idMapper;

  @Inject
  FaqRequestMapper(
      @Nonnull PaginationRequestMapper<Faq, FaqCursor> paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull IdMapper idMapper) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.idMapper = idMapper;
  }

  @Nonnull
  CreateFaqCommand toCommand(@Nonnull CreateFaqRequest request) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceId::of, SpaceNotFoundException::new);
    final Set<LabelId> labelIds = idMapper.toDomainSkippingInvalid(request.labelIds(), LabelId::of);

    return CreateFaqCommand.newBuilder()
        .space(spaceId)
        .question(FaqQuestion.of(request.question()))
        .answer(FaqAnswer.of(request.answer()))
        .drafted(request.drafted())
        .labelIds(labelIds)
        .build();
  }

  @Nonnull
  AddLabelToFaqCommand toCommand(
      @Nonnull AddLabelToFaqRequest request, @Nonnull String faqIdString) {
    final FaqId faqId =
        idMapper.toDomainThrowingOnInvalid(faqIdString, FaqId::of, FaqNotFoundException::new);
    final LabelId labelId =
        idMapper.toDomainThrowingOnInvalid(
            request.labelId(), LabelId::of, LabelNotFoundException::new);
    return new AddLabelToFaqCommand(faqId, labelId);
  }

  @Nonnull
  GetFaqQuery toQuery(@Nonnull GetFaqRequest request) {
    final FaqId faqId =
        idMapper.toDomainThrowingOnInvalid(request.faqId(), FaqId::of, FaqNotFoundException::new);
    return new GetFaqQuery(faqId);
  }

  @Nonnull
  Query<Faq, FaqCursor> toQuery(@Nonnull ListFaqsRequest request) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), FaqCursor.class));

    // map filters
    final SpecificationBuilder<Faq> filters = SpecificationBuilder.newBuilder();

    if (request.spaceId() != null) {
      final SpaceId spaceId = idMapper.toDomainOrNull(request.spaceId(), SpaceId::of);
      if (spaceId != null) {
        filters.and(spaceOfFaqHasId(spaceId));
      }
    }
    if (request.drafted() != null) {
      filters.and(faqDraftedStatusIs(request.drafted()));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRules<Faq> sortRules =
          sortRuleMapper.toDomain(request.sortRules(), FaqSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Faq> mapSortRule(
      @Nonnull FaqSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final FaqSortField faqSortField =
        switch (sortFieldDto) {
          case QUESTION -> FaqSortField.QUESTION;
          case CREATED_AT -> FaqSortField.CREATED_AT;
        };
    return new FaqSortRule(faqSortField, sortDirection);
  }
}
