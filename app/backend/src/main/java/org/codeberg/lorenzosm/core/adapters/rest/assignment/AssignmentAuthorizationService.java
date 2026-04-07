/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.assignment;

import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.either;
import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.whenever;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentIdIs;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentIsNotPublished;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.userIsAdvising;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.userIsAssignedCandidate;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.userIsMemberOfSpaceOfAssignment;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.userIsOrganizerOfSpaceOfAssignment;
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
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AddAdvisorToAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.GetAssignmentQuery;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.services.assignment.AssignmentService;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class AssignmentAuthorizationService {

  private final AssignmentService assignmentService;
  private final SpaceService spaceService;
  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  AssignmentAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull AssignmentService assignmentService,
      @Nonnull SpaceService spaceService,
      @Nonnull AuthzUtils authzUtils) {
    this.assignmentService = assignmentService;
    this.subject = subject;
    this.spaceService = spaceService;
    this.authzUtils = authzUtils;
  }

  void authorizeAddAdvisorToAssignment(@Nonnull AddAdvisorToAssignmentCommand command) {
    authzUtils.ensureAuthenticated();
    final UserId subjectId = subject.getIdNonNull();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    final Specification<Assignment> spec =
        SpecificationBuilder.<Assignment>newBuilder()
            .and(assignmentIdIs(command.assignmentId()))
            .and(userIsOrganizerOfSpaceOfAssignment(subjectId))
            .build();
    if (!assignmentService.existsToSatisfy(spec)) {
      throw new ForbiddenException();
    }
  }

  @Nonnull
  GetAssignmentQuery authorizeGet(@Nonnull GetAssignmentQuery query) {
    final Specification<Assignment> filters =
        addAuthorizationFilters(
            SpecificationBuilder.newBuilder(assignmentIdIs(query.assignmentId())));
    if (!assignmentService.existsToSatisfy(filters)) {
      throw new AssignmentNotFoundException(query.assignmentId());
    }
    return query;
  }

  void authorizeUpdate(@Nonnull AssignmentDto assignment) {
    authzUtils.ensureAuthenticated();
    final UserId subjectId = subject.getIdNonNull();
    final SpaceId spaceId = SpaceId.of(assignment.getTeam().getSpaceId());
    final Specification<Space> subjectIsOrganizerOfSpace =
        spaceIdIs(spaceId).and(spaceOrganizerHasUserId(subjectId));
    if (!spaceService.existsToSatisfy(subjectIsOrganizerOfSpace)) {
      throw new ForbiddenException();
    }
  }

  @Nonnull
  Query<Assignment, AssignmentCursor> authorizeList(
      @Nonnull Query<Assignment, AssignmentCursor> query) {
    final Specification<Assignment> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.newBuilder(query)
        .filter(authorizationFilters)
        .build();
  }

  // read policy
  private @Nonnull Specification<Assignment> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Assignment> filters) {
    authzUtils.ensureAuthenticated();
    if (subject.isStudent() || subject.isProfessor()) {
      final UserId subjectId = subject.getIdNonNull();
      if (subject.isStudent()) {
        filters
            .and(userIsMemberOfSpaceOfAssignment(subjectId))
            .and(
                whenever(
                    assignmentIsNotPublished()
                        .then(
                            either(
                                userIsAssignedCandidate(subjectId), userIsAdvising(subjectId)))));
      }
      if (subject.isProfessor()) {
        filters.and(userIsOrganizerOfSpaceOfAssignment(subjectId));
      }
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }
    return filters.build();
  }
}
