/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqDraftedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqHasLabelInHierarchyOfLabelWithIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqMatchesTextSearchQuery;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.spaceOfFaqHasId;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.command.FaqCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqSortRuleDto.FaqSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.LabelRequestMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqSortRule.FaqSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
class FaqRequestMapper {

  private final LabelRequestMapper labelRequestMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  FaqRequestMapper(
      @Nonnull LabelRequestMapper labelRequestMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.labelRequestMapper = labelRequestMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  FaqCreationCommand toCreationCommand(@Nonnull FaqCreationRequest request) {
    return FaqCreationCommand.newBuilder()
        .space(
            idMapper.toDomainThrowingOnInvalid(
                request.spaceId(), SpaceIdExt::of, SpaceException::ofNotFound))
        .question(FaqQuestion.of(request.question()))
        .answer(FaqAnswer.of(request.answer()))
        .drafted(request.drafted())
        .labelIds(idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of))
        .build();
  }

  @Nonnull
  FaqUpdateCommand toUpdateCommand(@Nonnull FaqDto currentFaq, @Nonnull JsonNode patch) {
    var update = FaqUpdateCommand.newBuilder(FaqIdExt.of(currentFaq.id()));
    jsonPatchUtil
        .applyMergePatch(FaqDto.class, currentFaq, patch)
        .forEachChangedField(
            (fieldName, patchedFaq) -> {
              switch (fieldName) {
                case FaqDto.QUESTION_KEY -> update.question(FaqQuestion.of(patchedFaq.question()));
                case FaqDto.ANSWER_KEY -> update.answer(FaqAnswer.of(patchedFaq.answer()));
                case FaqDto.DRAFTED_KEY -> update.drafted(patchedFaq.drafted());
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  FaqLabelAssignmentCommand toLabelAssignmentCommand(
      @Nonnull String faqIdString, @Nonnull String labelIdString) {
    final FaqIdExt faqId =
        idMapper.toDomainThrowingOnInvalid(faqIdString, FaqIdExt::of, FaqException::ofNotFound);
    final LabelIdExt labelId =
        idMapper.toDomainThrowingOnInvalid(
            labelIdString, LabelIdExt::of, LabelException::ofNotFound);
    return new FaqLabelAssignmentCommand(faqId, labelId);
  }

  @Nonnull
  FaqFetchQuery toFetchQuery(@Nonnull String faqId) {
    return doToFetchQuery(FaqFetchRequest.ofDefault(faqId), null);
  }

  @Nonnull
  FaqFetchQuery toFetchQuery(
      @Nonnull FaqFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  FaqFetchOptions toFetchOptions(
      @Nonnull FaqFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  FaqListQuery toListQuery(@Nonnull FaqListRequest request) {
    final var query =
        FaqListQuery.newBuilder(
                paginationRequestMapper.toDomain(request.paginationOptions(), FaqCursor.class))
            .labelsSortRules(
                labelRequestMapper.mapSortRules(request.listOptions().labelsSortRules()))
            .labelsLimit(request.listOptions().labelsLimit())
            .answerHeadlineOptions(
                HeadlineOptions.newBuilder()
                    .minWords(request.listOptions().answerHeadlineMinWords())
                    .maxWords(request.listOptions().answerHeadlineMaxWords())
                    .maxFragments(request.listOptions().answerHeadlineMaxFragments())
                    .build())
            .answerSummaryCutoff(request.listOptions().answerSummaryCutoff());

    // map search query
    if (request.textSearchQuery() != null) {
      query
          .textSearchQuery(request.textSearchQuery())
          .andFilterBy(faqMatchesTextSearchQuery(request.textSearchQuery()))
          .sortBy(new TextSearchRelevanceSortRule(request.textSearchQuery(), SortDirection.DESC));
    }

    // map filters
    final Builder<Faq> filters = Specification.newBuilder();

    if (request.spaceId() != null) {
      final SpaceIdExt spaceId = idMapper.toDomainOrNull(request.spaceId(), SpaceIdExt::of);
      if (spaceId != null) {
        filters.and(spaceOfFaqHasId(spaceId));
      }
    }
    if (request.drafted() != null) {
      filters.and(faqDraftedStatusIs(request.drafted()));
    }
    if (!request.labelIds().isEmpty()) {
      final Set<LabelIdExt> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of);
      filters.and(faqHasLabelInHierarchyOfLabelWithIdIn(labelIds));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    // map optional fields
    query.fieldsToInclude(
        request.listOptions().fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return query.build();
  }

  private @Nonnull FaqFetchQuery doToFetchQuery(
      @Nonnull FaqFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final FaqIdExt faqId =
        idMapper.toDomainThrowingOnInvalid(request.faqId(), FaqIdExt::of, FaqException::ofNotFound);
    return new FaqFetchQuery(faqId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull FaqFetchOptions doToFetchOptions(
      @Nonnull FaqFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return FaqFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .labelsSortRules(labelRequestMapper.mapSortRules(fetchOptionsDto.labelsSortRules()))
        .labelsLimit(fetchOptionsDto.labelsLimit())
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull FaqSortRule mapSortRule(
      @Nonnull FaqSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final FaqSortField faqSortField =
        switch (sortFieldDto) {
          case QUESTION -> FaqSortField.QUESTION;
          case CREATED_AT -> FaqSortField.CREATED_AT;
        };
    return new FaqSortRule(faqSortField, sortDirection);
  }

  private @Nonnull FaqFetchOptionalField mapFetchOptionalField(
      @Nonnull FaqFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case LABELS -> FaqFetchOptionalField.LABELS;
      case CAPABILITIES -> FaqFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull FaqListOptionalField mapListOptionalField(
      @Nonnull FaqListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case LABELS -> FaqListOptionalField.LABELS;
    };
  }
}
