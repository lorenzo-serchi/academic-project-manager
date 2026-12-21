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
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TeamDomainService;

@ApplicationScoped
public class TeamVerificationRequestDomainService {

  // Domain Assertion
  private static final BiDomainAssertion<TeamVerificationRequest, SpaceMember> accepting =
      (request, reviewer, runner) -> {
        if (!reviewer.getUserId().equals(request.getTeam().getLeaderUserId())) {
          runner.addException(RequestException::ofOnlyTeamLeaderCanReviewTheRequest);
        }
      };

  private static final BiDomainAssertion<TeamVerificationRequest, SpaceMember> denying =
      (request, reviewer, runner) -> {
        if (!reviewer.getUserId().equals(request.getTeam().getLeaderUserId())) {
          runner.addException(RequestException::ofOnlyTeamLeaderCanReviewTheRequest);
        }
      };

  private final RequestDomainService requestDomainService;
  private final TeamDomainService teamDomainService;
  private final RequestRepository requestRepository;

  @Inject
  public TeamVerificationRequestDomainService(
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull TeamDomainService teamDomainService,
      @Nonnull RequestRepository requestRepository) {
    this.requestDomainService = requestDomainService;
    this.teamDomainService = teamDomainService;
    this.requestRepository = requestRepository;
  }

  /**
   * <strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * space}.
   */
  public TeamVerificationRequest createTeamVerificationRequest(
      @Nonnull Team team,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    getCreatingAssertion().assertFor(team, requester);
    final TeamVerificationRequest request =
        RequestFactory.initializeTeamVerificationRequest(team, message, requester, now);
    // FIXME [requirements] should the team be (transactionally) locked (not allow new members)
    //  after the request is created?
    requestRepository.add(request);
    return request;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, {@code requester}, and
   *       its {@code team}.
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   *   <li>1 query is performed.
   * </ul>
   */
  public void reviewTeamVerificationRequest(
      @Nonnull TeamVerificationRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull Instant now) {
    if (accepted) {
      accepting.assertFor(request, reviewer);
      teamDomainService.verifyTeam(request.getTeam(), now);
      request.accept(reviewer, now);
    } else {
      denying.assertFor(request, reviewer);
      requestDomainService.denyRequest(request, reviewer, reasonOfDenial, now);
    }
  }

  public @Nonnull DomainCapability canRequestVerification(
      @Nonnull Team team, @Nullable SpaceMember spaceMember) {
    if (spaceMember == null) return DomainCapability.ofUnavailable();
    return DomainCapability.fromDomainAssertion(getCreatingAssertion(), team, spaceMember);
  }

  @Nonnull
  BiDomainAssertion<TeamVerificationRequest, SpaceMember> getAcceptingAssertion() {
    return accepting;
  }

  @Nonnull
  BiDomainAssertion<TeamVerificationRequest, SpaceMember> getDenyingAssertion() {
    return denying;
  }

  private @Nonnull BiDomainAssertion<Team, SpaceMember> getCreatingAssertion() {
    return (team, requester, runner) -> {
      teamDomainService.getTeamVerifyingAssertion().runWith(team, runner);
      if (!team.getLeaderUserId().equals(requester.getUserId())) {
        runner.addException(RequestException::ofOnlyLeaderCanRequestTeamVerification);
      }
    };
  }
}
