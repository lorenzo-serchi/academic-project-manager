/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqIsNotDrafted;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.userIsMemberOfTheSpaceOfTheFaq;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.userIsTheOrganizerOfTheSpaceOfTheFaq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.FaqService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class FaqAuthorizationService {

  private final UserIdentity subject;
  private final AuthzUtils authzUtils;
  private final FaqService faqService;

  @Inject
  FaqAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull AuthzUtils authzUtils,
      @Nonnull FaqService faqService) {
    this.subject = subject;
    this.authzUtils = authzUtils;
    this.faqService = faqService;
  }

  void authorizeFaqCreation(@Nonnull FaqCreationCommand command) {
    doAuthorizeFaqCreation(command.spaceId());
  }

  @Nonnull
  UserIdExt authorizeFaqUpdate(@Nonnull FaqDto faq) {
    return doAuthorizeFaqWrite(FaqIdExt.of(faq.id()));
  }

  void authorizeFaqTombstoning(@Nonnull FaqIdExt faqId) {
    doAuthorizeFaqWrite(faqId);
  }

  void authorizeFaqLabelAssignment(@Nonnull FaqLabelAssignmentCommand command) {
    doAuthorizeFaqLabelsChange(command.faqId());
  }

  void authorizeFaqLabelRemoval(@Nonnull FaqLabelAssignmentCommand command) {
    doAuthorizeFaqLabelsChange(command.faqId());
  }

  @Nonnull
  FaqFetchQuery authorizeFaqFetchQuery(@Nonnull FaqFetchQuery query) {
    if (!faqService.existsToSatisfy(faqIdIs(query.faqId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  FaqListQuery authorizeFaqListQuery(@Nonnull FaqListQuery query) {
    return FaqListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isFaqCreationAuthorized(@Nonnull SpaceIdExt spaceId) {
    return AuthzCapability.fromAuthzAssertion(() -> doAuthorizeFaqCreation(spaceId));
  }

  /** <strong>Performance note</strong>: 0-2 queries are performed */
  @Nonnull
  FaqCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull FaqDto faq) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(() -> doAuthorizeFaqWrite(FaqIdExt.of(faq.id())));
    final AuthzCapability labelsChangeCapability =
        AuthzCapability.fromAuthzAssertion(() -> doAuthorizeFaqLabelsChange(FaqIdExt.of(faq.id())));
    return new FaqCapabilities<>(
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        labelsChangeCapability,
        labelsChangeCapability,
        writeCapability);
  }

  // write policy
  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private void doAuthorizeFaqCreation(@Nonnull SpaceIdExt spaceId) {
    authzUtils.assertSubjectIsOrganizerOfSpace(spaceId);
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private @Nonnull UserIdExt doAuthorizeFaqWrite(@Nonnull FaqIdExt faqId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!faqService.existsToSatisfy(
        faqIdIs(faqId).and(userIsTheOrganizerOfTheSpaceOfTheFaq(subjectId)))) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private void doAuthorizeFaqLabelsChange(@Nonnull FaqIdExt faqId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!faqService.existsToSatisfy(
        faqIdIs(faqId).and(userIsTheOrganizerOfTheSpaceOfTheFaq(subjectId)))) {
      throw new ForbiddenException();
    }
  }

  // read policy
  private @Nonnull Specification<Faq> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsMemberOfTheSpaceOfTheFaq(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheFaq(subjectId).and(faqIsNotDrafted());
    } else {
      throw new ForbiddenException();
    }
  }
}
