/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.teamIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.teamIsNotDiscoverable;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.userIsLeaderOfTheTeam;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.userIsMemberOfTheSpaceOfTheTeam;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.userIsOrganizerOfTheSpaceOfTheTeam;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.userIsTeamMember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.RequestAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.TeamMemberAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TeamService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class TeamAuthorizationService {

  private final TeamMemberAuthorizationService teamMemberAuthorizationService;
  private final RequestAuthorizationService requestAuthorizationService;
  private final TeamService teamService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  TeamAuthorizationService(
      @Nonnull TeamMemberAuthorizationService teamMemberAuthorizationService,
      @Nonnull RequestAuthorizationService requestAuthorizationService,
      @Nonnull UserIdentity subject,
      @Nonnull TeamService teamService,
      @Nonnull AuthzUtils authzUtils) {
    this.teamMemberAuthorizationService = teamMemberAuthorizationService;
    this.requestAuthorizationService = requestAuthorizationService;
    this.teamService = teamService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeTeamCreation() {
    return doAuthorizeTeamCreation();
  }

  void authorizeTeamTombstoning(@Nonnull TeamIdExt teamId) {
    doAuthorizeTeamTombstoning(teamId);
  }

  @Nonnull
  UserIdExt authorizeTeamUpdate(@Nonnull TeamDto team, @Nonnull TeamUpdateCommand updateCmd) {
    return doAuthorizeTeamWrite(team, updateCmd);
  }

  @Nonnull
  TeamFetchQuery authorizeTeamFetchQuery(@Nonnull TeamFetchQuery query) {
    if (!teamService.existsToSatisfy(teamIdIs(query.teamId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  TeamListQuery authorizeTeamListQuery(@Nonnull TeamListQuery query) {
    return TeamListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isTeamCreationAuthorized() {
    return AuthzCapability.fromAuthzAssertion(this::doAuthorizeTeamCreation);
  }

  @Nonnull
  TeamCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull TeamDto team) {
    final TeamIdExt teamId = TeamIdExt.of(team.id());
    final AuthzCapability discoverableChangeCapability =
        AuthzCapability.fromAuthzAssertion(() -> authorizeDiscoverableUpdate(team));
    return new TeamCapabilities<>(
        teamMemberAuthorizationService.isTeamMemberCreationAuthorized(),
        teamMemberAuthorizationService.isLeaveAuthorized(),
        discoverableChangeCapability,
        discoverableChangeCapability,
        AuthzCapability.fromAuthzAssertion(() -> authorizeVerifiedUpdate(teamId)),
        requestAuthorizationService.isRequestCreationAuthorized(RequestType.TEAM_VERIFICATION),
        AuthzCapability.ofGranted(),
        AuthzCapability.ofGranted(),
        AuthzCapability.fromAuthzAssertion(() -> doAuthorizeTeamTombstoning(teamId)));
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeTeamCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  /** <strong>Performance note:</strong> 0-1 queries are performed */
  private @Nonnull UserIdExt doAuthorizeTeamWrite(
      @Nonnull TeamDto team, @Nonnull TeamUpdateCommand updateCmd) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (updateCmd.verified() != null) {
      authorizeVerifiedUpdate(TeamIdExt.of(team.id()));
    }
    if (updateCmd.discoverable() != null) {
      authorizeDiscoverableUpdate(team);
    }
    return subjectId;
  }

  /** <strong>Performance note:</strong> 0-1 queries are performed */
  private void authorizeVerifiedUpdate(@Nonnull TeamIdExt teamId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!teamService.existsToSatisfy(
        teamIdIs(teamId).and(userIsOrganizerOfTheSpaceOfTheTeam(subjectId)))) {
      throw new ForbiddenException();
    }
  }

  private void authorizeDiscoverableUpdate(@Nonnull TeamDto team) {
    authzUtils.assertAuthenticated();
    if (!subject.hasId(team.leader().id())) {
      throw new ForbiddenException();
    }
  }

  private void doAuthorizeTeamTombstoning(@Nonnull TeamIdExt teamId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isProfessor()) {
      if (!teamService.existsToSatisfy(
          teamIdIs(teamId).and(userIsOrganizerOfTheSpaceOfTheTeam(subjectId)))) {
        throw new ForbiddenException();
      }
    } else if (subject.isStudent()) {
      if (!teamService.existsToSatisfy(teamIdIs(teamId).and(userIsLeaderOfTheTeam(subjectId)))) {
        throw new ForbiddenException();
      }
    } else {
      throw new ForbiddenException();
    }
  }

  // read policy
  private @Nonnull Specification<Team> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsMemberOfTheSpaceOfTheTeam(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheTeam(subjectId)
          .and(whenever(teamIsNotDiscoverable()).then(userIsTeamMember(subjectId)));
    } else {
      throw new ForbiddenException();
    }
  }
}
