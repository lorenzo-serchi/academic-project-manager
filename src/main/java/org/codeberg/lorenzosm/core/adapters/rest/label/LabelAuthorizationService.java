/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label;

import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.labelIdIs;
import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.userIsMemberOfTheSpaceOfTheLabel;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.label.in.CreateLabelCommand;
import org.codeberg.lorenzosm.core.application.dto.label.in.GetLabelQuery;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.services.label.LabelService;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
public class LabelAuthorizationService {

  private final LabelService labelService;
  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  LabelAuthorizationService(
      @Nonnull LabelService labelService,
      @Nonnull LoggedUser subject,
      @Nonnull AuthzUtils authzUtils) {
    this.labelService = labelService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  void authorizeCreate(@Nonnull CreateLabelCommand command) {
    authzUtils.ensureOrganizerOfSpace(command.spaceId());
  }

  @Nonnull
  GetLabelQuery authorizeGet(@Nonnull GetLabelQuery query) {
    // define policy
    final Specification<Label> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(labelIdIs(query.labelId())));

    // fetch the label to enforce the policy
    final Optional<LabelSummaryDto> label =
        labelService.listLabels(Query.with(filters)).getData().stream().findFirst();

    // if query was successful then the client may fetch the full representation
    if (label.isPresent()) {
      final LabelSummaryDto foundLabel = label.get();
      final String requestedLabelId = query.labelId().asString();
      if (requestedLabelId.equals(foundLabel.getId())) {
        return query;
      } else {
        throw new LabelNotFoundException(query.labelId());
      }
    } else {
      throw new LabelNotFoundException(query.labelId());
    }
  }

  @Nonnull
  Query<Label> authorizeList(@Nonnull Query<Label> query) {
    final Specification<Label> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());

    return Query.<Label>newBuilder(query).filter(authorizationFilters).build();
  }

  // read policy
  private Specification<Label> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Label> filters) {
    authzUtils.ensureAuthenticated();

    // if subject is a professor or student, they must be a member of the same space the label
    // belongs to
    if (subject.isProfessor() || subject.isStudent()) {
      filters.and(userIsMemberOfTheSpaceOfTheLabel(subject.getIdNonNull()));
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }

    return filters.build();
  }
}
