/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq;

import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.faqDraftedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.spaceOfFaqHasId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.CreateFaqRequest;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.ListFaqsRequest;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqAnswer;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;

@Dependent
class FaqRequestMapper {

  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;

  @Inject
  FaqRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper, @Nonnull IdMapper idMapper) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
  }

  @Nonnull
  CreateFaqCommand toCommand(@Nonnull CreateFaqRequest request) {

    final SpaceId spaceId;
    try {
      spaceId = SpaceId.of(request.spaceId());
    } catch (InvalidEntityIdException e) {
      throw new SpaceNotFoundException(request.spaceId());
    }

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
  Query<Faq> toQuery(@Nonnull ListFaqsRequest request) {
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

    return Query.<Faq>newBuilder()
        .filter(filters.build())
        .pagination(paginationRequestMapper.toQuery(request.paginationRequest()))
        .build();
  }
}
