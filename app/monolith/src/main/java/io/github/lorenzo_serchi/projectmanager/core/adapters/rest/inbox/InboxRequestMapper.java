/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com> 
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox;

import static java.util.stream.Collectors.toMap;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.inboxEntrySeenStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.inboxEntryUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.updateOfTheInboxEntryHasTypeIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.updateOfTheInboxEntryIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.updateOfTheInboxEntryIsCreatedBefore;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.RestException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxEntryListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxEntrySortRuleDto.InboxEntrySortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxUpdateCommand.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out.InboxDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out.InboxSubscriptionDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntrySortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntrySortRule.InboxEntrySortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.InboxEntryDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.UpdateTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.UpdateTypeMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class InboxRequestMapper {

  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final UpdateTypeMapper updateTypeMapper;
  private final JsonPatchUtil jsonPatchUtil;
  private final IdMapper idMapper;

  @Inject
  InboxRequestMapper(
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull UpdateTypeMapper updateTypeMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil,
      @Nonnull IdMapper idMapper) {
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.updateTypeMapper = updateTypeMapper;
    this.jsonPatchUtil = jsonPatchUtil;
    this.idMapper = idMapper;
  }

  @Nonnull
  InboxUpdateCommand toUpdateCommand(
      @Nonnull InboxDto currentInbox, @Nonnull UserIdExt userId, @Nonnull JsonNode patch) {
    var update = InboxUpdateCommand.newBuilder(userId);
    jsonPatchUtil
        .applyMergePatch(InboxDto.class, currentInbox, patch)
        .forEachChangedField(
            (fieldName, patchedInbox) -> {
              if (fieldName.equals(InboxDto.SUBSCRIPTIONS_KEY)) {
                toUpdatesForInboxSubscriptions(update, currentInbox, patchedInbox);
              } else {
                throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  InboxEntryUpdateCommand toUpdateCommand(
      @Nonnull InboxEntryDto currentEntry, @Nonnull UserIdExt userId, @Nonnull JsonNode jsonNode) {
    var updateCmd =
        InboxEntryUpdateCommand.newBuilder(UpdateIdExt.of(currentEntry.id())).userId(userId);
    jsonPatchUtil
        .applyMergePatch(InboxEntryDto.class, currentEntry, jsonNode)
        .forEachChangedField(
            (fieldName, patchedEntry) -> {
              if (fieldName.equals(InboxEntryDto.SEEN_KEY)) {
                updateCmd.seen(patchedEntry.seen());
              } else {
                throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return updateCmd.build();
  }

  @Nonnull
  InboxFetchQuery toFetchQuery(@Nonnull UserIdExt requesterUserId) {
    return doToFetchQuery(InboxFetchRequest.ofDefault(), requesterUserId);
  }

  @Nonnull
  InboxFetchQuery toFetchQuery(
      @Nonnull InboxFetchRequest request, @Nonnull UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  InboxEntryFetchQuery toInboxEntryFetchQuery(
      @Nonnull String updateIdString, @Nonnull UserIdExt userId) {
    final UpdateIdExt updateId =
        idMapper.toDomainThrowingOnInvalid(
            updateIdString, UpdateIdExt::of, InboxException::ofEntryNotFound);
    return new InboxEntryFetchQuery(updateId, userId);
  }

  @Nonnull
  InboxFetchOptions toFetchOptions(@Nonnull InboxFetchOptionsDto fetchOptionsDto) {
    return doToFetchOptions(fetchOptionsDto);
  }

  @Nonnull
  InboxEntryListQuery toListQuery(
      @Nonnull InboxEntryListRequest request, @Nonnull UserIdExt userId) {
    final var query =
        InboxEntryListQuery.newBuilder(
            paginationRequestMapper.toDomain(request.paginationOptions(), InboxEntryCursor.class));

    // map filters
    final Specification.Builder<InboxEntry> filters = Specification.newBuilder();

    filters.and(inboxEntryUserIdIs(userId));

    if (!request.types().isEmpty()) {
      final Set<UpdateType> types =
          request.types().stream().map(updateTypeMapper::toDomain).collect(Collectors.toSet());
      filters.and(updateOfTheInboxEntryHasTypeIn(types));
    }
    if (request.seen() != null) {
      filters.and(inboxEntrySeenStatusIs(request.seen()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(updateOfTheInboxEntryIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(updateOfTheInboxEntryIsCreatedBefore(request.createdBefore()));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    return query.build();
  }

  private @Nonnull InboxFetchQuery doToFetchQuery(
      @Nonnull InboxFetchRequest request, @Nonnull UserIdExt requesterUserId) {
    return new InboxFetchQuery(requesterUserId, doToFetchOptions(request.fetchOptions()));
  }

  private @Nonnull InboxFetchOptions doToFetchOptions(
      @Nonnull InboxFetchOptionsDto fetchOptionsDto) {
    return InboxFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .build();
  }

  private void toUpdatesForInboxSubscriptions(
      @Nonnull Builder inboxUpdateBuilder,
      @Nonnull InboxDto currentInbox,
      @Nonnull InboxDto patchedInbox) {
    final Map<UpdateTypeDto, Boolean> currentSubscriptions =
        currentInbox.subscriptions().get().stream()
            .collect(toMap(InboxSubscriptionDto::type, InboxSubscriptionDto::active));
    final Map<UpdateTypeDto, Boolean> patchedSubscriptions =
        patchedInbox.subscriptions().get().stream()
            .collect(toMap(InboxSubscriptionDto::type, InboxSubscriptionDto::active));

    // check no subscription keys were removed...
    final Set<UpdateTypeDto> removedKeys = currentSubscriptions.keySet();
    removedKeys.removeAll(patchedSubscriptions.keySet());
    if (!removedKeys.isEmpty()) {
      throw RestException.ofMandatoryField(removedKeys.stream().findAny().get().toString());
    }
    // ... or added
    final Set<UpdateTypeDto> addedKeys = patchedSubscriptions.keySet();
    addedKeys.removeAll(currentSubscriptions.keySet());
    if (!addedKeys.isEmpty()) {
      throw RestException.ofCannotSetNonExistentField(
          addedKeys.stream().findAny().get().toString());
    }

    // map changed values to the update command
    for (Map.Entry<UpdateTypeDto, Boolean> currentSubscription : currentSubscriptions.entrySet()) {
      final Boolean desiredSubscriptionEnabled =
          patchedSubscriptions.get(currentSubscription.getKey());
      if (desiredSubscriptionEnabled == null) {
        throw RestException.ofFieldCannotBeSetToNull(currentSubscription.getKey().toString());
      }
      if (!Objects.equals(currentSubscription.getValue(), desiredSubscriptionEnabled)) {
        if (desiredSubscriptionEnabled) {
          inboxUpdateBuilder.addSubscription(
              updateTypeMapper.toDomain(currentSubscription.getKey()));
        } else {
          inboxUpdateBuilder.removeSubscription(
              updateTypeMapper.toDomain(currentSubscription.getKey()));
        }
      }
    }
  }

  private @Nonnull InboxEntrySortRule mapSortRule(
      @Nonnull InboxEntrySortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final InboxEntrySortField inboxEntrySortField =
        switch (sortFieldDto) {
          case CREATED_AT -> InboxEntrySortField.CREATED_AT;
        };
    return new InboxEntrySortRule(inboxEntrySortField, sortDirection);
  }

  public UpdateTypeMapper getUpdateTypeMapper() {
    return updateTypeMapper;
  }

  private @Nonnull InboxFetchOptionalField mapFetchOptionalField(
      @Nonnull InboxFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case SUBSCRIPTIONS -> InboxFetchOptionalField.SUBSCRIPTIONS;
    };
  }
}
