/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.IdpService;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command.UserReadModelSynchronizationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command.UserUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.UserMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.UserQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.UserService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Email;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Phone;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Picture;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User.UserLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSummary;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.UserDomainService;

@Dependent
class DefaultUserService extends AbstractApplicationService<User> implements UserService {

  private final UserRepository userRepository;
  private final UserQueryRepository userQueryRepository;
  private final UserMapper userMapper;
  private final UserDomainService userDomainService;
  private final IdpService idpService;

  @Inject
  DefaultUserService(
      @Nonnull UserRepository userRepository,
      @Nonnull UserQueryRepository userQueryRepository,
      @Nonnull UserMapper userMapper,
      @Nonnull UserDomainService userDomainService,
      @Nonnull IdpService idpService) {
    super(userRepository);
    this.userRepository = userRepository;
    this.userQueryRepository = userQueryRepository;
    this.userMapper = userMapper;
    this.userDomainService = userDomainService;
    this.idpService = idpService;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void syncUserReadModel(@Nonnull UserReadModelSynchronizationCommand syncCmd) {
    final Optional<User> existingUser =
        userRepository.loadById(syncCmd.userId(), Loading.with(UserLoadableField.ROLES).build());
    if (existingUser.isPresent()) {
      final User user = existingUser.get();
      if (!user.getFirstName().equals(syncCmd.firstName())) {
        user.setFirstName(syncCmd.firstName());
      }
      if (!user.getLastName().equals(syncCmd.lastName())) {
        user.setLastName(syncCmd.lastName());
      }
      if (user.isEmailVerified() != syncCmd.emailVerified()) {
        user.setEmailVerified(syncCmd.emailVerified());
      }
      if (!user.getUsername().equals(syncCmd.username())) {
        user.setUsername(syncCmd.username());
      }
      if (user.isEnabled() != (syncCmd.enabled())) {
        user.setEnabled(syncCmd.enabled());
      }
      if (user.getRoles().size() != syncCmd.roles().size()
          || !user.getRoles().containsAll(syncCmd.roles())) {
        userDomainService.changeUserRoles(user, syncCmd.roles());
      }
    } else {
      userDomainService.createUser(
          User.newBuilder()
              .userId(syncCmd.userId())
              .firstName(syncCmd.firstName())
              .lastName(syncCmd.lastName())
              .email(syncCmd.email())
              .emailVerified(syncCmd.emailVerified())
              .username(syncCmd.username())
              .enabled(syncCmd.enabled())
              .roles(syncCmd.roles())
              .createdAt(syncCmd.createdAt()));
    }
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull UserDto updateUser(
      @Nonnull UserUpdateCommand updateCmd, @Nonnull UserFetchOptions fetchOptions) {
    final User user = loadUser(updateCmd.userId(), fetchOptions);

    final NullableUpdate<UserSummary> userSummaryUpdate = updateCmd.summary();
    if (userSummaryUpdate != null) {
      final UserSummary updatedSummary = userSummaryUpdate.get();
      user.changeSummary(updatedSummary);
    }

    final NullableUpdate<UserAbout> userAboutUpdate = updateCmd.about();
    if (userAboutUpdate != null) {
      final UserAbout updatedAbout = userAboutUpdate.get();
      user.changeAbout(updatedAbout);
    }

    final NullableUpdate<Picture> profilePictureUpdate = updateCmd.profilePicture();
    if (profilePictureUpdate != null) {
      final Picture updatedProfilePicture = profilePictureUpdate.get();
      user.changeProfilePicture(updatedProfilePicture);
    }

    final NullableUpdate<Phone> contactPhoneUpdate = updateCmd.contactPhone();
    if (contactPhoneUpdate != null) {
      final Phone updatedContactPhone = contactPhoneUpdate.get();
      user.changeContactPhone(updatedContactPhone);
    }

    final NullableUpdate<Email> contactEmailUpdate = updateCmd.contactEmail();
    if (contactEmailUpdate != null) {
      final Email updatedContactEmail = contactEmailUpdate.get();
      user.changeContactEmail(updatedContactEmail);
    }

    // TODO [messaging] publish events

    return constructDto(user, fetchOptions);
  }

  @Override
  public boolean tombstoneUser(@Nonnull UserIdExt userId) {
    // TODO [messaging] publish events
    return idpService.tombstoneUser(userId);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<UserDto> listUsers(@Nonnull UserListQuery query) {
    final CursoredPage<UserEntityDto> users = userQueryRepository.findAll(query);
    return userMapper.toAppPageDto(users, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull UserDto getUser(@Nonnull UserFetchQuery query) {
    final User user = loadUser(query.userId(), query.fetchOptions());
    return constructDto(user, query.fetchOptions());
  }

  private @Nonnull User loadUser(
      @Nonnull UserIdExt userId, @Nonnull UserFetchOptions fetchOptions) {
    final Set<UserLoadableField> fieldsToLoad = new HashSet<>();
    for (UserFetchOptionalField fieldToInclude : fetchOptions.fieldsToInclude()) {
      if (Objects.requireNonNull(fieldToInclude) == UserFetchOptionalField.ROLES) {
        fieldsToLoad.add(UserLoadableField.ROLES);
      }
    }
    return userRepository
        .loadById(userId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> UserException.ofNotFound(userId));
  }

  /**
   * Constructs a {@code TopicDto} from the provided {@code topic} and {@code fetchOptions}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code user} is expected to be loaded with its {@code roles} if {@link
   *       UserFetchOptionalField#ROLES ROLES} is required in {@code fetchOptions}.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  private @Nonnull UserDto constructDto(
      @Nonnull User user, @Nonnull UserFetchOptions fetchOptions) {
    // optionally construct domain capabilities
    final UserCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(UserFetchOptionalField.CAPABILITIES)
            ? getCapabilities(user)
            : null;
    return userMapper.toAppDto(user, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  private @Nonnull UserCapabilities<DomainCapability> getCapabilities(@Nonnull User user) {
    return new UserCapabilities<>(
        userDomainService.canChangeUserSummary(user),
        userDomainService.canChangeAbout(user),
        userDomainService.canChangeProfilePicture(user),
        userDomainService.canChangeContactEmail(user),
        userDomainService.canChangeContactPhone(user));
  }
}
