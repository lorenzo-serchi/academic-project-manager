/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.parentMessageIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.topicOfMessageHasId;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.projectmanager.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.command.TopicMessageCreationRequest;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageFetchOptionalFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageFetchOptionsDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageFetchRequest;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageListRequest;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageSortRuleDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageSortRuleDto.TopicMessageSortFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule.TopicMessageSortField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageText;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class TopicMessageRequestMapper {

  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  public TopicMessageRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  TopicMessageCreationCommand toCreationCommand(
      @Nonnull TopicMessageCreationRequest request, @Nonnull UserIdExt creatorUserId) {
    return TopicMessageCreationCommand.newBuilder()
        .topicId(
            idMapper.toDomainThrowingOnInvalid(
                request.topicId(), TopicIdExt::of, TopicException::ofNotFound))
        .parentMessageId(
            request.parentMessageId() != null
                ? idMapper.toDomainThrowingOnInvalid(
                    request.parentMessageId(),
                    TopicMessageIdExt::of,
                    TopicMessageException::ofNotFound)
                : null)
        .text(TopicMessageText.of(request.text()))
        .creatorUserId(creatorUserId)
        .build();
  }

  @Nonnull
  TopicMessageUpdateCommand toUpdateCommand(
      @Nonnull TopicMessageDto currentMessage, @Nonnull JsonNode patch) {
    final var update =
        TopicMessageUpdateCommand.newBuilder(TopicMessageIdExt.of(currentMessage.id()));
    jsonPatchUtil
        .applyMergePatch(TopicMessageDto.class, currentMessage, patch)
        .forEachChangedField(
            (fieldName, patchedMessage) -> {
              switch (fieldName) {
                case TopicMessageDto.TEXT_KEY ->
                    update.messageText(TopicMessageText.of(patchedMessage.text()));
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  TopicMessageFetchQuery toFetchQuery(
      @Nonnull TopicMessageFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  TopicMessageFetchQuery toFetchQuery(@Nonnull String messageId) {
    return doToFetchQuery(TopicMessageFetchRequest.ofDefault(messageId), null);
  }

  @Nonnull
  TopicMessageFetchOptions toFetchOptions(
      @Valid TopicMessageFetchOptionsDto fetchOptionsDto, UserIdExt creatorUserId) {
    return doToFetchOptions(fetchOptionsDto, creatorUserId);
  }

  Optional<TopicMessageListQuery> toListQuery(@Nonnull TopicMessageListRequest request) {
    final var query =
        TopicMessageListQuery.newBuilder(
            paginationRequestMapper.toDomain(
                request.paginationOptions(), TopicMessageCursor.class));

    // map filters
    if (request.topicId() != null) {
      final TopicIdExt topicId = idMapper.toDomainOrNull(request.topicId(), TopicIdExt::of);
      if (topicId != null) {
        query.andFilterBy(topicOfMessageHasId(topicId));
      } else {
        return Optional.empty();
      }
    }
    if (request.parentMessageId() != null) {
      final TopicMessageIdExt messageId =
          idMapper.toDomainOrNull(request.parentMessageId(), TopicMessageIdExt::of);
      if (messageId != null) {
        query.andFilterBy(parentMessageIdIs(messageId));
      }
    }

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(doMapSortRules(request.sortRules()));
    }

    return Optional.of(query.build());
  }

  public @Nonnull List<TopicMessageSortRule> mapSortRules(
      @Nonnull List<TopicMessageSortRuleDto> sortRuleDtos) {
    return doMapSortRules(sortRuleDtos);
  }

  private @Nonnull TopicMessageFetchQuery doToFetchQuery(
      @Nonnull TopicMessageFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final TopicMessageIdExt messageId =
        idMapper.toDomainThrowingOnInvalid(
            request.messageId(), TopicMessageIdExt::of, TopicMessageException::ofNotFound);
    return new TopicMessageFetchQuery(
        messageId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull TopicMessageFetchOptions doToFetchOptions(
      @Nonnull TopicMessageFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return TopicMessageFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull List<TopicMessageSortRule> doMapSortRules(
      @Nonnull List<TopicMessageSortRuleDto> sortRuleDtos) {
    return sortRuleDtos.stream()
        .map(msr -> sortRuleMapper.toDomain(msr, this::doMapSortRule))
        .toList();
  }

  private @Nonnull TopicMessageSortRule doMapSortRule(
      @Nonnull TopicMessageSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final TopicMessageSortField topicMessageSortField =
        switch (sortFieldDto) {
          case CREATED_AT -> TopicMessageSortField.CREATED_AT;
        };
    return new TopicMessageSortRule(topicMessageSortField, sortDirection);
  }

  private @Nonnull TopicMessageFetchOptionalField mapFetchOptionalField(
      @Nonnull TopicMessageFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CAPABILITIES -> TopicMessageFetchOptionalField.CAPABILITIES;
    };
  }
}
