/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.Collections.emptySet;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.inboxEntryUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.updateOfTheInboxEntryHasId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSpecification.inboxIsSubscribedTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSpecification.inboxUserIdIsIn;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out.InboxDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.InboxEntryDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.InboxEntryMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.InboxMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.InboxEntryQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.InboxEntryEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.InboxService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox.InboxLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.InboxDomainService;

@Dependent
public class DefaultInboxService implements InboxService {

  private final Clock clock;
  private final UpdateRepository updateRepository;
  private final InboxRepository inboxRepository;
  private final InboxEntryRepository inboxEntryRepository;
  private final InboxEntryQueryRepository inboxEntryQueryRepository;
  private final InboxMapper inboxMapper;
  private final InboxEntryMapper inboxEntryMapper;
  private final InboxDomainService inboxDomainService;

  @Inject
  DefaultInboxService(
      @Nonnull Clock clock,
      @Nonnull UpdateRepository updateRepository,
      @Nonnull InboxRepository inboxRepository,
      @Nonnull InboxEntryRepository inboxEntryRepository,
      @Nonnull InboxEntryQueryRepository inboxEntryQueryRepository,
      @Nonnull InboxMapper inboxMapper,
      @Nonnull InboxEntryMapper inboxEntryMapper,
      @Nonnull InboxDomainService inboxDomainService) {
    this.clock = clock;
    this.updateRepository = updateRepository;
    this.inboxRepository = inboxRepository;
    this.inboxEntryRepository = inboxEntryRepository;
    this.inboxEntryQueryRepository = inboxEntryQueryRepository;
    this.inboxMapper = inboxMapper;
    this.inboxEntryMapper = inboxEntryMapper;
    this.inboxDomainService = inboxDomainService;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull InboxDto updateInbox(
      @Nonnull InboxUpdateCommand updateCmd, @Nonnull InboxFetchOptions fetchOptions) {
    final Inbox inbox =
        loadInbox(
            updateCmd.userId(),
            fetchOptions,
            Loading.with(
                    updateCmd.subscriptionsToAdd() != null
                        ? Set.of(InboxLoadableField.USER_ROLES)
                        : emptySet())
                .andWith(
                    updateCmd.subscriptionsToRemove() != null
                        ? Set.of(InboxLoadableField.SUBSCRIPTIONS)
                        : emptySet())
                .build());

    final NonNullableUpdate<Set<UpdateType>> subscriptionsToAddUpdate =
        updateCmd.subscriptionsToAdd();
    if (subscriptionsToAddUpdate != null) {
      inboxDomainService.addInboxSubscriptions(inbox, subscriptionsToAddUpdate.get());
    }

    final NonNullableUpdate<Set<UpdateType>> subscriptionsToRemoveUpdate =
        updateCmd.subscriptionsToRemove();
    if (subscriptionsToRemoveUpdate != null) {
      inboxDomainService.removeInboxSubscriptions(inbox, subscriptionsToRemoveUpdate.get());
    }

    return inboxMapper.toAppDto(inbox, fetchOptions.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull InboxDto getInbox(@Nonnull InboxFetchQuery query) {
    final Inbox inbox = loadInbox(query.userId(), query.fetchOptions());
    return inboxMapper.toAppDto(inbox, query.fetchOptions().fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void createInboxEntries(@Nonnull InboxEntryCreationCommand command) {
    final Update update =
        updateRepository
            .loadById(command.updateId())
            .orElseThrow(() -> UpdateException.ofNotFound(command.updateId()));
    final Set<Inbox> targetInboxes =
        inboxRepository.loadAll(
            inboxUserIdIsIn(command.targetUserIds()).and(inboxIsSubscribedTo(update.getType())));
    inboxDomainService.createInboxEntries(update, targetInboxes);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull InboxEntryDto updateInboxEntry(@Nonnull InboxEntryUpdateCommand cmd) {
    final InboxEntry inboxEntry =
        inboxEntryRepository
            .loadBy(
                inboxEntryUserIdIs(cmd.userId()).and(updateOfTheInboxEntryHasId(cmd.updateId())),
                Loading.with(InboxEntryLoadableField.INBOX)
                    .andWith(InboxEntryLoadableField.UPDATE)
                    .build())
            .orElseThrow(() -> InboxException.ofEntryNotFound(cmd.updateId()));

    final NonNullableUpdate<Boolean> seenUpdate = cmd.seen();
    if (seenUpdate != null) {
      inboxDomainService.changeInboxEntrySeenStatus(inboxEntry, seenUpdate.get(), clock.instant());
    }

    return inboxEntryMapper.toAppDto(inboxEntry);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull InboxEntryDto getInboxEntry(@Nonnull InboxEntryFetchQuery query) {
    return inboxEntryRepository
        .loadBy(
            inboxEntryUserIdIs(query.userId()).and(updateOfTheInboxEntryHasId(query.updateId())),
            Loading.with(InboxEntryLoadableField.UPDATE).build())
        .map(inboxEntryMapper::toAppDto)
        .orElseThrow(() -> InboxException.ofEntryNotFound(query.updateId()));
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<InboxEntryDto> listInboxEntries(
      @Nonnull InboxEntryListQuery query) {
    final CursoredPage<InboxEntryEntityDto> updates = inboxEntryQueryRepository.findAll(query);
    return inboxEntryMapper.toAppPageDto(updates);
  }

  /** Loads the inbox alongside its subscriptions depending on {@code fetchOptions}. */
  private @Nonnull Inbox loadInbox(
      @Nonnull UserIdExt userId, @Nonnull InboxFetchOptions fetchOptions) {
    return loadInbox(userId, fetchOptions, EntityLoadStrategy.ofDefault());
  }

  /** Loads the inbox alongside its subscriptions depending on {@code fetchOptions}. */
  private @Nonnull Inbox loadInbox(
      @Nonnull UserIdExt userId,
      @Nonnull InboxFetchOptions fetchOptions,
      @Nonnull EntityLoadStrategy<InboxLoadableField> loadStrategy) {
    final var compositeLoadStrategy = EntityLoadStrategy.copyOf(loadStrategy);
    if (fetchOptions.fieldsToInclude().contains(InboxFetchOptionalField.SUBSCRIPTIONS)) {
      compositeLoadStrategy.andWith(InboxLoadableField.SUBSCRIPTIONS);
    }
    return inboxRepository
        .loadById(userId, compositeLoadStrategy.build())
        .orElseThrow(() -> InboxException.ofNotFoundForUserWithId(userId));
  }
}
