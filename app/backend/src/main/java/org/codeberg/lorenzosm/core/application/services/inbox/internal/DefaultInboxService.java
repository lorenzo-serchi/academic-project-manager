/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.inbox.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.CreateUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.GetUpdateQuery;
import org.codeberg.lorenzosm.core.application.dto.inbox.out.InboxDto;
import org.codeberg.lorenzosm.core.application.dto.update.in.ChangeUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateDto;
import org.codeberg.lorenzosm.core.application.mappers.InboxMapper;
import org.codeberg.lorenzosm.core.application.mappers.UpdateMapper;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.domain.model.inbox.Inbox;
import org.codeberg.lorenzosm.core.domain.model.inbox.InboxFactory;
import org.codeberg.lorenzosm.core.domain.model.inbox.InboxRepository;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateRepository;
import org.codeberg.lorenzosm.core.domain.model.inbox.exceptions.InboxException;
import org.codeberg.lorenzosm.core.domain.model.inbox.exceptions.InboxNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.inbox.exceptions.UpdateNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class DefaultInboxService implements InboxService {

  private final InboxRepository inboxRepository;
  private final UpdateRepository updateRepository;
  private final UpdateQueryRepository updateQueryRepository;
  private final InboxMapper inboxMapper;
  private final UpdateMapper updateMapper;

  @Inject
  DefaultInboxService(
      @Nonnull InboxRepository inboxRepository,
      @Nonnull UpdateRepository updateRepository,
      @Nonnull UpdateQueryRepository updateQueryRepository,
      @Nonnull InboxMapper inboxMapper,
      @Nonnull UpdateMapper updateMapper) {
    this.inboxRepository = inboxRepository;
    this.updateRepository = updateRepository;
    this.updateQueryRepository = updateQueryRepository;
    this.inboxMapper = inboxMapper;
    this.updateMapper = updateMapper;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull UpdateDto getUpdate(@Nonnull GetUpdateQuery query) {
    return updateRepository
        .findByIdForUser(query.updateId(), query.userId(), NoLoadStrategy.instance())
        .map(updateMapper::toDto)
        .orElseThrow(() -> new UpdateNotFoundException(query.updateId()));
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public void addUpdate(@Nonnull CreateUpdateCommand command) {
    final Set<Inbox> inboxes =
        inboxRepository.findForUsersListeningForUpdateType(
            command.targetUserIds(), command.updateType(), NoLoadStrategy.instance());
    for (Inbox inbox : inboxes) {
      final Update update =
          InboxFactory.initializeUpdate(
              command.updateType(), command.payload(), inbox, command.createdAt());
      inbox.increaseUnseenUpdates();
      updateRepository.add(update);
    }
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull InboxDto getInbox(@Nonnull UserId userId) {
    return inboxRepository
        .findOfUser(userId, Inbox.LoadStrategy.LOAD_WITH_PREFERENCES)
        .map(i -> inboxMapper.toDto(i, i.getUpdatePreferences()))
        .orElseThrow(InboxNotFoundException::new);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull UpdateDto changeUpdate(@Nonnull ChangeUpdateCommand command) {
    final Update update =
        updateRepository
            .findByIdForUser(command.updateId(), command.userId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new UpdateNotFoundException(command.updateId()));

    final org.codeberg.lorenzosm.common.util.Update<Boolean> seenChange = command.seen();
    if (seenChange != null) {
      final boolean changedSeen = seenChange.getNonNull();
      if (changedSeen) {
        update.markAsSeen();
        update.getInbox().decreaseUnseenUpdates();
      } else {
        throw InboxException.ofCannotUnmarkUpdateAsSeen();
      }
    }

    return updateMapper.toDto(update);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<UpdateDto> listUpdates(
      @Nonnull Query<Update, UpdateCursor> query) {
    final CursoredPage<UpdateEntityDto> updates = updateQueryRepository.findAll(query);
    return updateMapper.toListableAppDtos(updates);
  }
}
