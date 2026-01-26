/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq;

import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.faqIsNotDrafted;
import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.userIsMemberOfTheSpaceOfTheFaq;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIdIs;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceOrganizerHasUserId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class FaqAuthorizationService {

  private final LoggedUser subject;
  private final SpaceService spaceService;
  private final AuthzUtils authzUtils;

  @Inject
  FaqAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull SpaceService spaceService,
      @Nonnull AuthzUtils authzUtils) {
    this.subject = subject;
    this.spaceService = spaceService;
    this.authzUtils = authzUtils;
  }

  void authorizeCreate(@Nonnull CreateFaqCommand command) {
    authzUtils.ensureAuthenticated();
    final UserId subjectId = subject.getIdNonNull();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    // creator must be the organizer of the target space
    final Specification<Space> spec =
        SpecificationBuilder.<Space>newBuilder()
            .and(spaceIdIs(command.spaceId()))
            .and(spaceOrganizerHasUserId(subjectId))
            .build();
    if (!spaceService.existsToSatisfy(spec)) {
      throw new ForbiddenException();
    }
  }

  @Nonnull
  Query<Faq> authorizeList(@Nonnull Query<Faq> query) {
    final Specification<Faq> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.<Faq>newBuilder(query).filter(authorizationFilters).build();
  }

  // policy for reading
  private @Nonnull Specification<Faq> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Faq> filters) {
    authzUtils.ensureAuthenticated();

    if (subject.isStudent()) {
      filters.and(faqIsNotDrafted());
    }
    if (subject.isProfessor() || subject.isStudent()) {
      filters.and(userIsMemberOfTheSpaceOfTheFaq(subject.getIdNonNull()));
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }

    return filters.build();
  }
}
