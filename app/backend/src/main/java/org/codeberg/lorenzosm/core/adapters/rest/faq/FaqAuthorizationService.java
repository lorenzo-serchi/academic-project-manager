/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq;

import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.faqIdIs;
import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.faqIsNotDrafted;
import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.userIsMemberOfTheSpaceOfTheFaq;
import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.userIsOrganizerOfTheSpaceOfTheFaq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.faq.in.AddLabelToFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.dto.faq.in.GetFaqQuery;
import org.codeberg.lorenzosm.core.application.services.faq.FaqService;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class FaqAuthorizationService {

  private final LoggedUser subject;
  private final AuthzUtils authzUtils;
  private final FaqService faqService;

  @Inject
  FaqAuthorizationService(
      @Nonnull LoggedUser subject, @Nonnull AuthzUtils authzUtils, @Nonnull FaqService faqService) {
    this.subject = subject;
    this.authzUtils = authzUtils;
    this.faqService = faqService;
  }

  void authorizeCreate(@Nonnull CreateFaqCommand command) {
    authzUtils.ensureOrganizerOfSpace(command.spaceId());
  }

  void authorizeAssignFaqLabel(@Nonnull AddLabelToFaqCommand command) {
    authzUtils.ensureAuthenticated();
    final UserId subjectId = subject.getIdNonNull();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    final Specification<Faq> spec =
        SpecificationBuilder.<Faq>newBuilder()
            .and(faqIdIs(command.faqId()))
            // professor must be the organizer
            .and(userIsOrganizerOfTheSpaceOfTheFaq(subjectId))
            .build();
    if (!faqService.existsToSatisfy(spec)) {
      throw new ForbiddenException();
    }
  }

  @Nonnull
  GetFaqQuery authorizeGet(@Nonnull GetFaqQuery query) {
    final Specification<Faq> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(faqIdIs(query.faqId())));
    if (!faqService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  Query<Faq, FaqCursor> authorizeList(@Nonnull Query<Faq, FaqCursor> query) {
    final Specification<Faq> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.newBuilder(query).filter(authorizationFilters).build();
  }

  // policy for reading
  private @Nonnull Specification<Faq> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Faq> filters) {
    authzUtils.ensureAuthenticated();
    if (subject.isProfessor() || subject.isStudent()) {
      filters.and(userIsMemberOfTheSpaceOfTheFaq(subject.getIdNonNull()));
      if (subject.isStudent()) {
        filters.and(faqIsNotDrafted());
      }
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }
    return filters.build();
  }
}
