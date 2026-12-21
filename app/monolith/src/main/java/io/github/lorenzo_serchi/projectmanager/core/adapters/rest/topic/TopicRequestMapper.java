/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.assignmentOfTopicHasIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicHasLabelInHierarchyOfLabelWithIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicHasUrgencyGreaterThanOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicHasUrgencyLessThan;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicMatchesTextSearchQuery;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicWasCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicWasCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicWasLastActiveAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicWasLastActiveBefore;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.LabelRequestMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.command.TopicCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicSortRuleDto.TopicSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.TopicMessageRequestMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicSortRule.TopicSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.TopicUrgencyMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicBody;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class TopicRequestMapper {

  private final TopicMessageRequestMapper topicMessageRequestMapper;
  private final LabelRequestMapper labelRequestMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final TopicUrgencyMapper topicUrgencyMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  TopicRequestMapper(
      @Nonnull TopicMessageRequestMapper topicMessageRequestMapper,
      @Nonnull LabelRequestMapper labelRequestMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull TopicUrgencyMapper topicUrgencyMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.topicMessageRequestMapper = topicMessageRequestMapper;
    this.labelRequestMapper = labelRequestMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.topicUrgencyMapper = topicUrgencyMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  TopicCreationCommand toCreationCommand(
      @Nonnull TopicCreationRequest request, @Nonnull UserIdExt userId) {
    return TopicCreationCommand.newBuilder()
        .assignmentId(
            idMapper.toDomainThrowingOnInvalid(
                request.assignmentId(), AssignmentIdExt::of, AssignmentException::ofNotFound))
        .title(TopicTitle.of(request.title()))
        .body(TopicBody.of(request.body()))
        .urgency(topicUrgencyMapper.toDomain(request.urgency()))
        .labelIds(idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of))
        .creatorUserId(userId)
        .build();
  }

  @Nonnull
  TopicUpdateCommand toUpdateCommand(@Nonnull TopicDto currentTopic, @Nonnull JsonNode patch) {
    final var update = TopicUpdateCommand.newBuilder(TopicIdExt.of(currentTopic.id()));
    jsonPatchUtil
        .applyMergePatch(TopicDto.class, currentTopic, patch)
        .forEachChangedField(
            (fieldName, patchedTopic) -> {
              switch (fieldName) {
                case TopicDto.TITLE_KEY -> update.title(TopicTitle.of(patchedTopic.title()));
                case TopicDto.BODY_KEY -> update.body(TopicBody.of(patchedTopic.body()));
                case TopicDto.URGENCY_KEY ->
                    update.urgency(topicUrgencyMapper.toDomain(patchedTopic.urgency()));
                case TopicDto.LOCKED_KEY -> update.locked(patchedTopic.locked());
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  TopicLabelAssignmentCommand toLabelAssignmentCommand(
      @Nonnull String topicIdString, @Nonnull String labelIdString) {
    final TopicIdExt topicId =
        idMapper.toDomainThrowingOnInvalid(
            topicIdString, TopicIdExt::of, TopicException::ofNotFound);
    final LabelIdExt labelId =
        idMapper.toDomainThrowingOnInvalid(
            labelIdString, LabelIdExt::of, LabelException::ofNotFound);
    return new TopicLabelAssignmentCommand(topicId, labelId);
  }

  @Nonnull
  TopicFetchQuery toFetchQuery(@Nonnull String topicId) {
    return doToFetchQuery(TopicFetchRequest.ofDefault(topicId), null);
  }

  @Nonnull
  TopicFetchQuery toFetchQuery(
      @Nonnull TopicFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  TopicFetchOptions toFetchOptions(
      @Nonnull TopicFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  TopicListQuery toListQuery(@Nonnull TopicListRequest request) {
    final var query =
        TopicListQuery.newBuilder(
                paginationRequestMapper.toDomain(request.paginationOptions(), TopicCursor.class))
            .rootMessagesLimit(request.listOptions().rootMessagesLimit())
            .rootMessagesSortRules(
                topicMessageRequestMapper.mapSortRules(
                    request.listOptions().rootMessagesSortRules()))
            .labelsLimit(request.listOptions().labelsLimit())
            .labelsSortRules(
                labelRequestMapper.mapSortRules(request.listOptions().labelsSortRules()))
            .bodyHeadlineOptions(
                HeadlineOptions.newBuilder()
                    .minWords(request.listOptions().bodyHeadlineMinWords())
                    .maxWords(request.listOptions().bodyHeadlineMaxWords())
                    .maxFragments(request.listOptions().bodyHeadlineMaxFragments())
                    .build())
            .bodySummaryCutoff(request.listOptions().bodySummaryCutoff());

    // map search query
    if (request.textSearchQuery() != null) {
      query
          .textSearchQuery(request.textSearchQuery())
          .andFilterBy(topicMatchesTextSearchQuery(request.textSearchQuery()))
          .sortBy(new TextSearchRelevanceSortRule(request.textSearchQuery(), SortDirection.DESC));
    }

    // map filters
    final Builder<Topic> filters = Specification.newBuilder();

    if (!request.assignmentIdIn().isEmpty()) {
      final Set<AssignmentIdExt> assignmentIds =
          idMapper.toDomainSkippingInvalid(request.assignmentIdIn(), AssignmentIdExt::of);
      filters.and(assignmentOfTopicHasIdIn(assignmentIds));
    }
    if (request.urgencyGreaterThanOrEqual() != null) {
      final TopicUrgency urgency = topicUrgencyMapper.toDomain(request.urgencyGreaterThanOrEqual());
      filters.and(topicHasUrgencyGreaterThanOrEqualTo(urgency));
    }
    if (request.urgencyLessThan() != null) {
      final TopicUrgency urgency = topicUrgencyMapper.toDomain(request.urgencyLessThan());
      filters.and(topicHasUrgencyLessThan(urgency));
    }
    if (request.activeBefore() != null) {
      filters.and(topicWasLastActiveBefore(request.activeBefore()));
    }
    if (request.activeAfterOrAt() != null) {
      filters.and(topicWasLastActiveAfterOrAt(request.activeAfterOrAt()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(topicWasCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(topicWasCreatedBefore(request.createdBefore()));
    }
    if (!request.labelIds().isEmpty()) {
      final Set<LabelIdExt> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of);
      filters.and(topicHasLabelInHierarchyOfLabelWithIdIn(labelIds));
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

  private @Nonnull TopicFetchQuery doToFetchQuery(
      @Nonnull TopicFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final TopicIdExt topicId =
        idMapper.toDomainThrowingOnInvalid(
            request.topicId(), TopicIdExt::of, TopicException::ofNotFound);
    return new TopicFetchQuery(topicId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull TopicFetchOptions doToFetchOptions(
      @Nonnull TopicFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return TopicFetchOptions.newBuilder()
        .rootMessagesSortRules(
            topicMessageRequestMapper.mapSortRules(fetchOptionsDto.rootMessagesSortRules()))
        .rootMessagesLimit(fetchOptionsDto.rootMessagesLimit())
        .labelsSortRules(labelRequestMapper.mapSortRules(fetchOptionsDto.labelsSortRules()))
        .labelsLimit(fetchOptionsDto.labelsLimit())
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull TopicSortRule mapSortRule(
      @Nonnull TopicSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final TopicSortField topicSortField =
        switch (sortFieldDto) {
          case LAST_ACTIVE_AT -> TopicSortField.LAST_ACTIVE_AT;
          case CREATED_AT -> TopicSortField.CREATED_AT;
        };
    return new TopicSortRule(topicSortField, sortDirection);
  }

  private @Nonnull TopicFetchOptionalField mapFetchOptionalField(
      @Nonnull TopicFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CREATOR -> TopicFetchOptionalField.CREATOR;
      case LABELS -> TopicFetchOptionalField.LABELS;
      case ROOT_MESSAGES -> TopicFetchOptionalField.ROOT_MESSAGES;
      case CAPABILITIES -> TopicFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull TopicListOptionalField mapListOptionalField(
      @Nonnull TopicListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CREATOR -> TopicListOptionalField.CREATOR;
      case LABELS -> TopicListOptionalField.LABELS;
      case ROOT_MESSAGES -> TopicListOptionalField.ROOT_MESSAGES;
    };
  }
}
