/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team;

import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.whenever;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.teamIdIs;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.teamIsNotDiscoverable;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.userIsMemberOfTheSpaceOfTheTeam;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.userIsTeamMember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.team.in.GetTeamQuery;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.core.application.dto.team.in.UpdateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.services.team.TeamService;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class TeamAuthorizationService {

  private final TeamService teamService;
  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  TeamAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull TeamService teamService,
      @Nonnull AuthzUtils authzUtils) {
    this.teamService = teamService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserId authorizeCreate() {
    authzUtils.ensureAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  @Nonnull
  GetTeamQuery authorizeGet(@Nonnull GetTeamQuery query) {
    final Specification<Team> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(teamIdIs(query.teamId())));
    if (!teamService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  Query<Team, TeamCursor> authorizeList(@Nonnull Query<Team, TeamCursor> query) {
    final Specification<Team> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());

    return Query.newBuilder(query).filter(authorizationFilters).build();
  }

  void authorizeUpdate(@Nonnull TeamDto team, @Nonnull UpdateTeamCommand update) {
    authzUtils.ensureAuthenticated();

    if (!subject.isStudent() && !subject.isProfessor()) {
      throw new ForbiddenException();
    }

    if (!subject.isStudent()) {
      if (update.discoverable() != null) {
        throw new ForbiddenException();
      }
    } else {
      if (update.verified() != null) {
        throw new ForbiddenException();
      }
      final TeamMemberSummaryDto leader =
          team.getMembers().stream()
              .filter(TeamMemberSummaryDto::getLeader)
              .findFirst()
              .orElseThrow(ForbiddenException::new);
      if (!subject.hasId(leader.getUser().getId())) {
        throw new ForbiddenException();
      }
    }
  }

  // policy for reading
  private @Nonnull Specification<Team> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Team> filter) {
    authzUtils.ensureAuthenticated();

    // only admins, students and professors may view teams
    if (!subject.isAdmin() && !subject.isStudent() && !subject.isProfessor()) {
      throw new ForbiddenException();
    }

    // if the team is hidden, the user must be a team member, space organizer, or admin
    if (subject.isStudent() || subject.isProfessor()) {
      final UserId subjectId = subject.getIdNonNull();

      // students and professors must be members of the team's space
      filter.and(userIsMemberOfTheSpaceOfTheTeam(subject.getIdNonNull()));

      // students may only view assigned/unpublished tasks when they are assigned to them
      if (!subject.isProfessor()) {
        // FIXME: what about when the assignment the team worked on is published?
        filter.and(whenever(teamIsNotDiscoverable()).then(userIsTeamMember(subjectId)));
      }

    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }

    return filter.build();
  }
}
