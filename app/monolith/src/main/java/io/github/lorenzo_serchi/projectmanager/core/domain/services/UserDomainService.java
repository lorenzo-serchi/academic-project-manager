/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSpecification.inboxUserIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox.InboxLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User.Builder;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;

@ApplicationScoped
public class UserDomainService {

  private final InboxDomainService inboxDomainService;
  private final UserRepository userRepository;
  private final InboxRepository inboxRepository;

  @Inject
  public UserDomainService(
      @Nonnull InboxDomainService inboxDomainService,
      @Nonnull UserRepository userRepository,
      @Nonnull InboxRepository inboxRepository) {
    this.inboxDomainService = inboxDomainService;
    this.userRepository = userRepository;
    this.inboxRepository = inboxRepository;
  }

  public @Nonnull User createUser(@Nonnull User.Builder userBuilder) {
    final User user = userBuilder.build();
    userRepository.add(user);
    inboxDomainService.createInbox(user);
    return user;
  }

  public @Nonnull Set<User> createUsers(@Nonnull Set<User.Builder> userBuilders) {
    final Set<User> users = userBuilders.stream().map(Builder::build).collect(Collectors.toSet());
    userRepository.addAll(users);
    inboxDomainService.createInboxes(users);
    return users;
  }

  public void changeUserRoles(@Nonnull User user, @Nonnull Set<UserRole> newRoles) {
    // change roles
    final Set<UserRole> oldRoles = user.getRoles();
    user.setRoles(newRoles);
    // refresh inbox subscriptions
    final Inbox userInbox =
        inboxRepository
            .loadBy(inboxUserIs(user), Loading.with(InboxLoadableField.SUBSCRIPTIONS).build())
            .orElseThrow(() -> InboxException.ofNotFoundForUser(user));
    inboxDomainService.refreshInboxSubscriptions(userInbox, oldRoles, newRoles);
  }

  public @Nonnull DomainCapability canChangeUserSummary(@Nonnull User user) {
    return DomainCapability.fromDomainAssertion(User.summaryChange, user);
  }

  public @Nonnull DomainCapability canChangeAbout(@Nonnull User user) {
    return DomainCapability.fromDomainAssertion(User.aboutChange, user);
  }

  public @Nonnull DomainCapability canChangeProfilePicture(@Nonnull User user) {
    return DomainCapability.fromDomainAssertion(User.profilePictureChange, user);
  }

  public @Nonnull DomainCapability canChangeContactPhone(@Nonnull User user) {
    return DomainCapability.fromDomainAssertion(User.contactPhoneChange, user);
  }

  public @Nonnull DomainCapability canChangeContactEmail(@Nonnull User user) {
    return DomainCapability.fromDomainAssertion(User.contactEmailChange, user);
  }
}
