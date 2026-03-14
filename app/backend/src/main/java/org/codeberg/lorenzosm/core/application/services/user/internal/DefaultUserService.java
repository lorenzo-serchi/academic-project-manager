/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.user.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Optional;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.IdpService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.dto.user.in.SynchronizeUserReadModelCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.UpdateUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserCursor;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.UserMapper;
import org.codeberg.lorenzosm.core.application.services.user.UserService;
import org.codeberg.lorenzosm.core.domain.model.inbox.Inbox;
import org.codeberg.lorenzosm.core.domain.model.inbox.InboxFactory;
import org.codeberg.lorenzosm.core.domain.model.inbox.InboxRepository;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Phone;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserAbout;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.core.domain.model.user.UserSummary;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;

@Dependent
class DefaultUserService extends AbstractApplicationService<User> implements UserService {

  private final UserRepository userRepository;
  private final UserQueryRepository userQueryRepository;
  private final UserMapper mapper;
  private final IdpService idpService;
  private final InboxRepository inboxRepository;

  @Inject
  DefaultUserService(
      @Nonnull UserRepository userRepository,
      @Nonnull UserQueryRepository userQueryRepository,
      @Nonnull UserMapper mapper,
      @Nonnull IdpService idpService,
      @Nonnull InboxRepository inboxRepository) {
    super(userQueryRepository);
    this.userRepository = userRepository;
    this.userQueryRepository = userQueryRepository;
    this.mapper = mapper;
    this.idpService = idpService;
    this.inboxRepository = inboxRepository;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public void syncUserReadModel(@Nonnull SynchronizeUserReadModelCommand syncCommand) {
    final Optional<User> existingUser =
        userRepository.findById(syncCommand.userId(), NoLoadStrategy.instance());
    if (existingUser.isPresent()) {
      final User user = existingUser.get();
      user.setFirstName(syncCommand.firstName());
      user.setLastName(syncCommand.lastName());
      user.setEmail(syncCommand.email());
      user.setEmailVerified(syncCommand.emailVerified());
      user.setUsername(syncCommand.username());
      user.setEnabled(syncCommand.enabled());
      user.setRoles(syncCommand.roles());
    } else {
      final User user =
          new User(
              syncCommand.userId(),
              syncCommand.firstName(),
              syncCommand.lastName(),
              syncCommand.email(),
              syncCommand.emailVerified(),
              syncCommand.username(),
              syncCommand.enabled(),
              syncCommand.roles(),
              syncCommand.createdAt());
      userRepository.add(user);

      final Inbox inbox = InboxFactory.initializeInbox(user);
      inboxRepository.add(inbox);
    }
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<UserSummaryDto> listUsers(@Nonnull Query<User, UserCursor> query) {
    final CursoredPage<UserEntityDto> users = userQueryRepository.findAll(query);
    return mapper.toListableAppDtos(users);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull UserDto getUser(@Nonnull GetUserQuery query) {
    final User user =
        userRepository
            .findById(query.userId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new UserNotFoundException(query.userId()));
    return mapper.toAppDto(user);
  }

  @Override
  public @Nonnull UserSummaryDto getUserSummary(@Nonnull GetUserQuery query) {
    final User user =
        userRepository
            .findById(query.userId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new UserNotFoundException(query.userId()));
    return mapper.toSummaryAppDto(user);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull UserDto updateUser(@Nonnull UpdateUserCommand updateCommand) {
    final User user =
        userRepository
            .findById(updateCommand.userId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new UserNotFoundException(updateCommand.userId()));

    final Update<UserSummary> userSummaryUpdate = updateCommand.summary();
    if (userSummaryUpdate != null) {
      final UserSummary updatedSummary = userSummaryUpdate.get();
      user.changeSummary(updatedSummary);
    }

    final Update<UserAbout> userAboutUpdate = updateCommand.about();
    if (userAboutUpdate != null) {
      final UserAbout updatedAbout = userAboutUpdate.get();
      user.changeAbout(updatedAbout);
    }

    final Update<Picture> profilePictureUpdate = updateCommand.profilePicture();
    if (profilePictureUpdate != null) {
      final Picture updatedProfilePicture = profilePictureUpdate.get();
      user.changeProfilePicture(updatedProfilePicture);
    }

    final Update<Phone> contactPhoneUpdate = updateCommand.contactPhone();
    if (contactPhoneUpdate != null) {
      final Phone updatedContactPhone = contactPhoneUpdate.get();
      user.changeContactPhone(updatedContactPhone);
    }

    final Update<Email> contactEmailUpdate = updateCommand.contactEmail();
    if (contactEmailUpdate != null) {
      final Email updatedContactEmail = contactEmailUpdate.get();
      user.changeContactEmail(updatedContactEmail);
    }

    return mapper.toAppDto(user);
  }

  @Override
  public boolean deleteUser(@Nonnull DeleteUserCommand deleteCommand) {
    return idpService.deleteUser(deleteCommand);
  }
}
