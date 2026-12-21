/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.messageIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.messageIsCreatedBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.messageIsNotPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.userIsAssignedCandidate;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.userIsMemberOfTheSpaceOfTheMessage;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.userIsOrganizerOfTheSpaceOfTheMessage;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TopicMessageService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class TopicMessageAuthorizationService {

  private final TopicMessageService topicMessageService;
  private final AuthzUtils authzUtils;
  private final UserIdentity subject;

  @Inject
  public TopicMessageAuthorizationService(
      @Nonnull TopicMessageService topicMessageService,
      @Nonnull AuthzUtils authzUtils,
      @Nonnull UserIdentity subject) {
    this.topicMessageService = topicMessageService;
    this.authzUtils = authzUtils;
    this.subject = subject;
  }

  @Nonnull
  UserIdExt authorizeMessageCreation() {
    return doAuthorizeMessageCreation();
  }

  @Nonnull
  UserIdExt authorizeMessageUpdate(@Nonnull TopicMessageDto message) {
    return doAuthorizeMessageWrite(TopicMessageIdExt.of(message.id()), message.creator());
  }

  void authorizeMessageTombstoning(@Nonnull TopicMessageIdExt messageId) {
    doAuthorizeMessageWrite(messageId, null);
  }

  @Nonnull
  TopicMessageFetchQuery authorizeMessageFetchQuery(@Nonnull TopicMessageFetchQuery query) {
    if (!topicMessageService.existsToSatisfy(
        messageIdIs(query.messageId()).and(getAuthorizationFilters()))) {
      throw TopicMessageException.ofNotFound(query.messageId());
    }
    return query;
  }

  @Nonnull
  TopicMessageListQuery authorizeMessageListQuery(@Nonnull TopicMessageListQuery query) {
    return TopicMessageListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isMessageCreationAuthorized() {
    return AuthzCapability.fromAuthzAssertion(this::doAuthorizeMessageCreation);
  }

  @Nonnull
  TopicMessageCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull TopicMessageDto message) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () -> doAuthorizeMessageWrite(TopicMessageIdExt.of(message.id()), message.creator()));
    return new TopicMessageCapabilities<>(
        AuthzCapability.fromAuthzAssertion(this::doAuthorizeMessageCreation),
        writeCapability,
        writeCapability);
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeMessageCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  private @Nonnull UserIdExt doAuthorizeMessageWrite(
      @Nonnull TopicMessageIdExt messageId, @Nullable SpaceMemberDto messageCreator) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    if (messageCreator != null) {
      if (!subject.hasId(Objects.requireNonNull(messageCreator.user()).get().id())) {
        throw new ForbiddenException();
      } else {
        if (!topicMessageService.existsToSatisfy(
            messageIdIs(messageId).and(messageIsCreatedBy(subjectId)))) {
          throw new ForbiddenException();
        }
      }
    }
    return subjectId;
  }

  // read policy
  // FIXME [maintainability] [security] this is the same read policy as a topic
  private @Nonnull Specification<TopicMessage> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsOrganizerOfTheSpaceOfTheMessage(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheMessage(subjectId)
          .and(whenever(messageIsNotPublished()).then(userIsAssignedCandidate(subjectId)));
    } else {
      throw new ForbiddenException();
    }
  }
}
