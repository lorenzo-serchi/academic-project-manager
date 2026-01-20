/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq;

import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.faqIsNotDrafted;
import static org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.userIsMemberOfTheSpaceOfTheFaq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.BaseAuthorizationService;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class FaqAuthorizationService extends BaseAuthorizationService {

  @Inject
  FaqAuthorizationService(@Nonnull LoggedUser subject) {
    super(subject);
  }

  @Nonnull
  UserId authorizeCreate() {
    ensureAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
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
    ensureAuthenticated();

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
