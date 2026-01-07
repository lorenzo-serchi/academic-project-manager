/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.rest.auth.BaseAuthorizationService;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.team.in.GetTeamQuery;
import org.codeberg.lorenzosm.core.application.dto.team.in.UpdateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.codeberg.lorenzosm.core.application.services.team.TeamService;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class TeamAuthorizationService extends BaseAuthorizationService {

  private final TeamService teamService;

  @Inject
  TeamAuthorizationService(@Nonnull LoggedUser subject, @Nonnull TeamService teamService) {
    super(subject);
    this.teamService = teamService;
  }

  @Nonnull
  UserId authorizeCreate() {
    ensureAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  @Nonnull
  GetTeamQuery authorizeGet(@Nonnull GetTeamQuery query) {
    // define policy
    final Specification<Team> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(teamIdIs(query.teamId())));

    // fetch the team to enforce the policy
    final Optional<TeamSummaryDto> team =
        teamService.listTeams(Query.with(filters)).getData().stream().findFirst();

    // if query was successful then the client may fetch the full representation
    if (team.isPresent()) {
      final TeamSummaryDto foundTeam = team.get();
      final String requestedTeamId = query.teamId().asString();
      if (requestedTeamId.equals(foundTeam.getId())) {
        return query;
      } else {
        throw new TeamNotFoundException(query.teamId());
      }
    } else {
      throw new TeamNotFoundException(query.teamId());
    }
  }

  @Nonnull
  Query<Team> authorizeList(@Nonnull Query<Team> query) {
    final Specification<Team> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());

    return Query.<Team>newBuilder(query).filter(authorizationFilters).build();
  }

  void authorizeUpdate(@Nonnull TeamDto team, @Nonnull UpdateTeamCommand update) {
    ensureAuthenticated();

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
      if(!subject.hasId(leader.getUser().getId())){
        throw new ForbiddenException();
      }
    }
  }

  // policy for reading
  private @Nonnull Specification<Team> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Team> filter) {
    ensureAuthenticated();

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
