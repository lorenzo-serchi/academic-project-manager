/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.teammember;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.either;
import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.whenever;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamMemberIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamMemberUserIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamOfTheTeamMemberIsHidden;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.userIsAdvisorToAssignmentOfTheTeam;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.userIsLeaderOfTheTeamOfTheTeamMember;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.userIsMemberOfTheSpaceOfTheTeamMember;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.userIsMemberOfTheTeamOfTheTeamMember;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.userIsOrganizerOfTheSpaceOfTheTeamMember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.UserIdentity;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.RequestAuthorizationService;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.out.TeamMemberCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.TeamMemberService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class TeamMemberAuthorizationService {

  private final RequestAuthorizationService requestAuthorizationService;
  private final TeamMemberService teamMemberService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  TeamMemberAuthorizationService(
      @Nonnull RequestAuthorizationService requestAuthorizationService,
      @Nonnull UserIdentity subject,
      @Nonnull TeamMemberService teamMemberService,
      @Nonnull AuthzUtils authzUtils) {
    this.requestAuthorizationService = requestAuthorizationService;
    this.teamMemberService = teamMemberService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeTeamMemberUpdate(@Nonnull TeamMemberIdExt teamMemberId) {
    return doAuthorizeTeamMemberWrite(teamMemberId);
  }

  void authorizeTeamMemberTombstoning(@Nonnull TeamMemberIdExt teamMemberId) {
    doAuthorizeTeamMemberTombstoning(teamMemberId);
  }

  @Nonnull
  TeamMemberFetchQuery authorizeTeamMemberFetchQuery(@Nonnull TeamMemberFetchQuery query) {
    if (!teamMemberService.existsToSatisfy(
        teamMemberIdIs(query.teamMemberId()).and(getAuthorizationFilters()))) {
      throw TeamMemberException.ofNotFound(query.teamMemberId());
    }
    return query;
  }

  @Nonnull
  TeamMemberListQuery authorizeTeamMemberListQuery(@Nonnull TeamMemberListQuery query) {
    return TeamMemberListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isTeamMemberCreationAuthorized() {
    return requestAuthorizationService.isRequestCreationAuthorized(RequestType.TEAM_JOIN);
  }

  public @Nonnull AuthzCapability isLeaveAuthorized() {
    return AuthzCapability.fromAuthzAssertion(this::doAuthorizeLeave);
  }

  @Nonnull
  TeamMemberCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull TeamMemberDto teamMember) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () -> doAuthorizeTeamMemberWrite(TeamMemberIdExt.of(teamMember.id())));
    return new TeamMemberCapabilities<>(writeCapability, writeCapability);
  }

  // write policy
  /** <strong>Performance note</strong>: 0-1 queries are performed. */
  private @Nonnull UserIdExt doAuthorizeTeamMemberWrite(@Nonnull TeamMemberIdExt teamMemberId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    if (!teamMemberService.existsToSatisfy(
        teamMemberIdIs(teamMemberId).and(teamMemberUserIdIs(subjectId)))) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed. */
  private void doAuthorizeTeamMemberTombstoning(@Nonnull TeamMemberIdExt teamMemberId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    if (!teamMemberService.existsToSatisfy(
        teamMemberIdIs(teamMemberId)
            .and(
                either(
                    teamMemberUserIdIs(subjectId),
                    userIsLeaderOfTheTeamOfTheTeamMember(subjectId))))) {
      throw new ForbiddenException();
    }
  }

  private void doAuthorizeLeave() {
    authzUtils.assertAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
  }

  // read policy
  private @Nonnull Specification<TeamMember> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsOrganizerOfTheSpaceOfTheTeamMember(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheTeamMember(subjectId)
          .and(
              whenever(teamOfTheTeamMemberIsHidden())
                  .then(
                      either(
                          userIsMemberOfTheTeamOfTheTeamMember(subjectId),
                          userIsAdvisorToAssignmentOfTheTeam(subjectId))));
    } else {
      throw new ForbiddenException();
    }
  }
}
