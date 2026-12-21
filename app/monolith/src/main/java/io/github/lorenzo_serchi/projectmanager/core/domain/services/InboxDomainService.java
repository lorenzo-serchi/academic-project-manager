/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSubscription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;

@ApplicationScoped
public class InboxDomainService {

  // allowed
  private static final Set<UpdateType> ALLOWED_ADMIN_SUBSCRIPTIONS = emptySet();
  private static final Set<UpdateType> ALLOWED_STUDENT_SUBSCRIPTIONS =
      Set.of(
          UpdateType.ASSIGNMENT_MILESTONE_CREATED,
          UpdateType.ANNOUNCEMENT_CREATED,
          UpdateType.ASSIGNMENT_CREATED,
          UpdateType.ASSIGNMENT_PROGRESS_REVIEWED,
          UpdateType.REQUEST_ACCEPTED,
          UpdateType.REQUEST_CANCELLED,
          UpdateType.REQUEST_DENIED,
          UpdateType.RESOURCE_CREATED,
          UpdateType.TEAM_JOIN_REQUESTED,
          UpdateType.TEAM_VERIFIED,
          UpdateType.TOPIC_CREATED);
  private static final Set<UpdateType> ALLOWED_PROFESSOR_SUBSCRIPTIONS =
      Set.of(
          UpdateType.ASSIGNMENT_MILESTONE_CREATED,
          UpdateType.ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
          UpdateType.REQUEST_ACCEPTED,
          UpdateType.REQUEST_CANCELLED,
          UpdateType.REQUEST_DENIED,
          UpdateType.RESOURCE_CREATED,
          UpdateType.STUDENT_JOINED_SPACE,
          UpdateType.TASK_ASSIGNMENT_REQUESTED,
          UpdateType.TEAM_VERIFICATION_REQUESTED,
          UpdateType.TEAM_VERIFIED,
          UpdateType.TOPIC_CREATED);
  // defaults
  private static final Set<UpdateType> DEFAULT_ADMIN_SUBSCRIPTIONS = emptySet();
  private static final Set<UpdateType> DEFAULT_STUDENT_SUBSCRIPTIONS =
      Set.of(
          UpdateType.ASSIGNMENT_MILESTONE_CREATED,
          UpdateType.ANNOUNCEMENT_CREATED,
          UpdateType.ASSIGNMENT_CREATED,
          UpdateType.ASSIGNMENT_PROGRESS_REVIEWED,
          UpdateType.REQUEST_ACCEPTED,
          UpdateType.REQUEST_CANCELLED,
          UpdateType.REQUEST_DENIED,
          UpdateType.RESOURCE_CREATED,
          UpdateType.TEAM_JOIN_REQUESTED,
          UpdateType.TEAM_VERIFIED,
          UpdateType.TOPIC_CREATED);
  private static final Set<UpdateType> DEFAULT_PROFESSOR_SUBSCRIPTIONS =
      Set.of(
          UpdateType.ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
          UpdateType.RESOURCE_CREATED,
          UpdateType.TASK_ASSIGNMENT_REQUESTED,
          UpdateType.TEAM_VERIFICATION_REQUESTED,
          UpdateType.TOPIC_CREATED);

  static {
    Validate.that(ALLOWED_ADMIN_SUBSCRIPTIONS, "ALLOWED_ADMIN_SUBSCRIPTIONS")
        .containsAll(DEFAULT_ADMIN_SUBSCRIPTIONS);
    Validate.that(ALLOWED_STUDENT_SUBSCRIPTIONS, "ALLOWED_STUDENT_SUBSCRIPTIONS")
        .containsAll(DEFAULT_STUDENT_SUBSCRIPTIONS);
    Validate.that(ALLOWED_PROFESSOR_SUBSCRIPTIONS, "ALLOWED_PROFESSOR_SUBSCRIPTIONS")
        .containsAll(DEFAULT_PROFESSOR_SUBSCRIPTIONS);
  }

  private final InboxRepository inboxRepository;
  private final InboxEntryRepository inboxEntryRepository;

  @Inject
  public InboxDomainService(
      @Nonnull InboxRepository inboxRepository,
      @Nonnull InboxEntryRepository inboxEntryRepository) {
    this.inboxRepository = inboxRepository;
    this.inboxEntryRepository = inboxEntryRepository;
  }

  private static @Nonnull Stream<UpdateType> getAllowedSubscriptionsForRole(
      @Nonnull UserRole userRole) {
    return switch (userRole) {
      case ADMIN -> ALLOWED_ADMIN_SUBSCRIPTIONS.stream();
      case STUDENT -> ALLOWED_STUDENT_SUBSCRIPTIONS.stream();
      case PROFESSOR -> ALLOWED_PROFESSOR_SUBSCRIPTIONS.stream();
    };
  }

  public static @Nonnull Set<UpdateType> getAllowedSubscriptionsForRoles(
      @Nonnull Set<UserRole> userRoles) {
    return userRoles.stream()
        .flatMap(InboxDomainService::getAllowedSubscriptionsForRole)
        .collect(Collectors.toSet());
  }

  private static @Nonnull Stream<UpdateType> getDefaultSubscriptionsForRole(
      @Nonnull UserRole userRole) {
    return switch (userRole) {
      case ADMIN -> DEFAULT_ADMIN_SUBSCRIPTIONS.stream();
      case PROFESSOR -> DEFAULT_PROFESSOR_SUBSCRIPTIONS.stream();
      case STUDENT -> DEFAULT_STUDENT_SUBSCRIPTIONS.stream();
    };
  }

  private static @Nonnull Set<UpdateType> getDefaultSubscriptionsForRoles(
      @Nonnull Set<UserRole> userRoles) {
    return userRoles.stream()
        .flatMap(InboxDomainService::getDefaultSubscriptionsForRole)
        .collect(Collectors.toSet());
  }

  /**
   * <strong>Performance note</strong>: {@code user} is expected to be loaded with its {@code
   * roles}.
   */
  void createInbox(@Nonnull User user) {
    inboxRepository.add(
        InboxFactory.newInboxBuilder(user)
            .subscribeTo(getDefaultSubscriptionsForRoles(user.getRoles()))
            .build());
  }

  /**
   * <strong>Performance note</strong>: {@code users} are expected to be loaded with their {@code
   * roles}.
   */
  void createInboxes(@Nonnull Set<User> users) {
    inboxRepository.addAll(
        users.stream()
            .map(
                user ->
                    InboxFactory.newInboxBuilder(user)
                        .subscribeTo(getDefaultSubscriptionsForRoles(user.getRoles()))
                        .build())
            .collect(Collectors.toSet()));
  }

  /**
   * <strong>Performance note</strong>: {@code inbox} is expected to be loaded with its {@code user}
   * (and its {@code roles})
   */
  public void addInboxSubscriptions(
      @Nonnull Inbox inbox, @Nonnull Set<UpdateType> subscriptionsToAdd) {
    if (!getAllowedSubscriptionsForRoles(inbox.getUser().getRoles())
        .containsAll(subscriptionsToAdd)) {
      throw InboxException.ofSubscriptionTypeNotAllowed();
    }
    inboxRepository.addSubscriptions(
        subscriptionsToAdd.stream()
            .map(type -> new InboxSubscription(inbox, type))
            .collect(Collectors.toSet()));
  }

  /**
   * <strong>Performance note</strong>: {@code inbox} is expected to be loaded with its {@code
   * subscriptions}.
   */
  public void removeInboxSubscriptions(
      @Nonnull Inbox inbox, @Nonnull Set<UpdateType> subscriptionsToRemove) {
    inboxRepository.removeSubscriptions(
        inbox,
        inbox.getSubscriptions().stream()
            .map(InboxSubscription::getType)
            .filter(subscriptionsToRemove::contains)
            .collect(Collectors.toSet()));
  }

  /**
   * <strong>Performance note</strong>: {@code inbox} is expected to be loaded with its {@code
   * subscriptions}.
   */
  void refreshInboxSubscriptions(
      @Nonnull Inbox inbox, @Nonnull Set<UserRole> oldRoles, @Nonnull Set<UserRole> newRoles) {
    final Set<UpdateType> allowedSubscriptions = getAllowedSubscriptionsForRoles(newRoles);
    // remove subscriptions...
    inboxRepository.removeSubscriptions(
        inbox,
        oldRoles.stream()
            // ... for each removed role's allowed subscriptions...
            .filter(oldRole -> !newRoles.contains(oldRole))
            .flatMap(InboxDomainService::getAllowedSubscriptionsForRole)
            // ... if that subscription is no longer allowed
            .filter(type -> !allowedSubscriptions.contains(type))
            .collect(Collectors.toSet()));
    // add subscriptions...
    inboxRepository.addSubscriptions(
        newRoles.stream()
            // ... for each newly added role...
            .filter(newRole -> !oldRoles.contains(newRole))
            // ... based on what that role's default subscriptions are
            .flatMap(InboxDomainService::getDefaultSubscriptionsForRole)
            .map(type -> new InboxSubscription(inbox, type))
            .collect(Collectors.toSet()));
  }

  public void createInboxEntries(@Nonnull Update update, @Nonnull Set<Inbox> targetInboxes) {
    inboxEntryRepository.addAll(
        targetInboxes.stream()
            .map(inbox -> new InboxEntry(inbox, update))
            .collect(Collectors.toSet()));
  }

  /**
   * <strong>Performance note</strong>: {@code inboxEntry} is expected to be loaded with its {@code
   * inbox}.
   */
  public void changeInboxEntrySeenStatus(
      @Nonnull InboxEntry inboxEntry, boolean seen, @Nonnull Instant now) {
    if (seen) {
      inboxEntry.markAsSeen(now);
      inboxEntry.getInbox().decreaseUnseenUpdates();
    } else {
      throw InboxException.ofCannotSetEntryToUnseen();
    }
  }
}
