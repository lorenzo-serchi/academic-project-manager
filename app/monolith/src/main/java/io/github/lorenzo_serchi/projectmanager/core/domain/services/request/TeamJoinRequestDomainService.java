/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TeamMemberDomainService;

@ApplicationScoped
public class TeamJoinRequestDomainService {

  // Domain Assertion
  private static final BiDomainAssertion<TeamJoinRequest, SpaceMember> accepting =
      (request, reviewer, runner) -> {
        if (!reviewer.getUserId().equals(request.getTeam().getLeaderUserId())) {
          runner.addException(RequestException::ofOnlyTeamLeaderCanReviewTheRequest);
        }
      };

  private static final BiDomainAssertion<TeamJoinRequest, SpaceMember> denying =
      (request, reviewer, runner) -> {
        if (!reviewer.getUserId().equals(request.getTeam().getLeaderUserId())) {
          runner.addException(RequestException::ofOnlyTeamLeaderCanReviewTheRequest);
        }
      };

  private final RequestRepository requestRepository;
  private final RequestDomainService requestDomainService;
  private final TeamMemberDomainService teamMemberDomainService;

  @Inject
  public TeamJoinRequestDomainService(
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull TeamMemberDomainService teamMemberDomainService) {
    this.requestRepository = requestRepository;
    this.requestDomainService = requestDomainService;
    this.teamMemberDomainService = teamMemberDomainService;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  public TeamJoinRequest createTeamJoinRequest(
      @Nonnull Team team,
      boolean publishingConsent,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    getCreatingAssertion().assertFor(team, requester);
    final TeamJoinRequest request =
        RequestFactory.initializeTeamJoinRequest(team, publishingConsent, message, requester, now);
    requestRepository.add(request);
    return request;
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * requester} and {@code team}.
   */
  public void reviewTeamJoinRequest(
      @Nonnull TeamJoinRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull Instant now) {
    if (accepted) {
      accepting.assertFor(request, reviewer);
      teamMemberDomainService.addCollaborator(
          request.getTeam(), request.getRequester(), request.getPublishingConsent(), now);
      request.accept(reviewer, now);
    } else {
      denying.assertFor(request, reviewer);
      requestDomainService.denyRequest(request, reviewer, reasonOfDenial, now);
    }
  }

  @Nonnull
  BiDomainAssertion<TeamJoinRequest, SpaceMember> getAcceptingAssertion() {
    return accepting;
  }

  @Nonnull
  BiDomainAssertion<TeamJoinRequest, SpaceMember> getDenyingAssertion() {
    return denying;
  }

  private @Nonnull BiDomainAssertion<Team, SpaceMember> getCreatingAssertion() {
    return (team, requester, runner) ->
        teamMemberDomainService.getTeamMemberCreationAssertion().runWith(team, requester, runner);
  }
}
