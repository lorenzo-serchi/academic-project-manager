/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicIsNotPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.userIsAssignedStudent;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.userIsCreatorOfTheTopic;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.userIsMemberOfTheSpaceOfTheTopic;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.userIsOrganizerOfTheSpaceOfTheTopic;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.TopicMessageAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TopicService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class TopicAuthorizationService {

  private final TopicMessageAuthorizationService topicMessageAuthorizationService;
  private final AuthzUtils authzUtils;
  private final UserIdentity subject;
  private final TopicService topicService;

  @Inject
  public TopicAuthorizationService(
      @Nonnull TopicMessageAuthorizationService topicMessageAuthorizationService,
      @Nonnull AuthzUtils authzUtils,
      @Nonnull UserIdentity subject,
      @Nonnull TopicService topicService) {
    this.topicMessageAuthorizationService = topicMessageAuthorizationService;
    this.authzUtils = authzUtils;
    this.subject = subject;
    this.topicService = topicService;
  }

  @Nonnull
  UserIdExt authorizeTopicCreation() {
    return doAuthorizeTopicCreation();
  }

  @Nonnull
  UserIdExt authorizeTopicUpdate(@Nonnull TopicDto topic) {
    return doAuthorizeTopicWrite(
        TopicIdExt.of(topic.id()), topic.creator() != null ? topic.creator().get() : null);
  }

  void authorizeTopicLabelAssignment(@Nonnull TopicLabelAssignmentCommand command) {
    doAuthorizeTopicLabelsChange(command.topicId());
  }

  void authorizeTopicLabelRemoval(@Nonnull TopicLabelAssignmentCommand command) {
    doAuthorizeTopicLabelsChange(command.topicId());
  }

  public void authorizeTopicTombstoning(@Nonnull TopicIdExt topicId) {
    doAuthorizeTopicWrite(topicId, null);
  }

  @Nonnull
  TopicFetchQuery authorizeTopicFetchQuery(@Nonnull TopicFetchQuery query) {
    if (!topicService.existsToSatisfy(topicIdIs(query.topicId()).and(getAuthorizationFilters()))) {
      throw TopicException.ofNotFound(query.topicId());
    }
    return query;
  }

  @Nonnull
  TopicListQuery authorizeTopicListQuery(@Nonnull TopicListQuery query) {
    return TopicListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isTopicCreationAuthorized() {
    return AuthzCapability.fromAuthzAssertion(this::doAuthorizeTopicCreation);
  }

  @Nonnull
  TopicCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull TopicDto topic) {
    final TopicIdExt topicId = TopicIdExt.of(topic.id());
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () ->
                doAuthorizeTopicWrite(
                    topicId, topic.creator() != null ? topic.creator().get() : null));
    final AuthzCapability labelChangeCapability =
        AuthzCapability.fromAuthzAssertion(() -> doAuthorizeTopicLabelsChange(topicId));
    return new TopicCapabilities<>(
        topicMessageAuthorizationService.isMessageCreationAuthorized(),
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        labelChangeCapability,
        labelChangeCapability);
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeTopicCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  private @Nonnull UserIdExt doAuthorizeTopicWrite(
      @Nonnull TopicIdExt topicId, @Nullable SpaceMemberDto topicCreator) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (topicCreator != null) {
      if (!subject.hasId(Objects.requireNonNull(topicCreator.user()).get().id())) {
        throw new ForbiddenException();
      }
    } else {
      if (!topicService.existsToSatisfy(
          topicIdIs(topicId).and(userIsCreatorOfTheTopic(subjectId)))) {
        throw new ForbiddenException();
      }
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 1 query is performed */
  private void doAuthorizeTopicLabelsChange(@Nonnull TopicIdExt topicId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!topicService.existsToSatisfy(
        topicIdIs(topicId).and(userIsOrganizerOfTheSpaceOfTheTopic(subjectId)),
        Tombstoned.INCLUDE)) {
      throw new ForbiddenException();
    }
  }

  // read policy
  private @Nonnull Specification<Topic> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsOrganizerOfTheSpaceOfTheTopic(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheTopic(subjectId)
          .and(whenever(topicIsNotPublished()).then(userIsAssignedStudent(subjectId)));
    } else {
      throw new ForbiddenException();
    }
  }
}
