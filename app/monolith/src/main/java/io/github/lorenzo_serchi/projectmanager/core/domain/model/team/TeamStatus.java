/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException.TeamError;

public enum TeamStatus {
  UNVERIFIED,
  VERIFIED,
  ACTIVE,
  RETIRED;

  static final BiDomainAssertion<TeamStatus, TeamStatus> transitioning =
      (status, target, runner) -> {
        // exhaustive switching
        @SuppressWarnings("unused")
        final var ignored =
            switch (status) {
              case UNVERIFIED ->
                  switch (target) {
                    case UNVERIFIED -> runner.addException(TeamException::ofAlreadyNotVerified);
                    case VERIFIED -> target;
                    case ACTIVE, RETIRED ->
                        runner.addException(TeamException::ofUnverifiedTeamNotAssignable);
                  };
              case VERIFIED ->
                  switch (target) {
                    case UNVERIFIED -> runner.addException(TeamException::ofCannotUnverifyTeam);
                    case VERIFIED -> runner.addException(TeamException::ofAlreadyVerified);
                    case ACTIVE -> target;
                    case RETIRED -> runner.addException(TeamException::ofInvalidStateTransition);
                  };
              case ACTIVE ->
                  switch (target) {
                    case UNVERIFIED -> runner.addException(TeamException::ofCannotUnverifyTeam);
                    case VERIFIED -> target;
                    case ACTIVE -> runner.addException(TeamException::ofAlreadyActive);
                    case RETIRED -> target;
                  };
              case RETIRED ->
                  switch (target) {
                    case UNVERIFIED, VERIFIED, ACTIVE ->
                        runner.addException(TeamException::ofInvalidStateTransition);
                    case RETIRED -> runner.addException(TeamException::ofAlreadyRetired);
                  };
            };
      };

  private static final Set<TeamStatus> UNVERIFIED_STATES = Set.of(UNVERIFIED);
  private static final Set<TeamStatus> UNASSIGNED_STATES = Set.of(UNVERIFIED, VERIFIED);
  private static final Set<TeamStatus> VERIFIED_STATES = negate(UNVERIFIED_STATES);
  private static final Set<TeamStatus> ASSIGNED_STATES = negate(UNASSIGNED_STATES);

  private static @Nonnull Set<TeamStatus> negate(@Nonnull Set<TeamStatus> states) {
    return Arrays.stream(values()).filter(s -> !states.contains(s)).collect(Collectors.toSet());
  }

  public static @Nonnull Set<TeamStatus> getVerifiedStates() {
    return VERIFIED_STATES;
  }

  public static @Nonnull Set<TeamStatus> getUnverifiedStates() {
    return UNVERIFIED_STATES;
  }

  public static @Nonnull Set<TeamStatus> getAssignedStates() {
    return ASSIGNED_STATES;
  }

  public static @Nonnull Set<TeamStatus> getUnassignedStates() {
    return UNASSIGNED_STATES;
  }

  public @Nonnull TeamStatus transitionTo(@Nonnull TeamStatus target) {
    transitioning.assertFor(
        this,
        target,
        notThrowingOn(
            TeamError.ALREADY_NOT_VERIFIED, TeamError.ALREADY_VERIFIED, TeamError.ALREADY_ACTIVE));
    return target;
  }

  public boolean isAssigned() {
    return ASSIGNED_STATES.contains(this);
  }

  public boolean isNotAssigned() {
    return UNASSIGNED_STATES.contains(this);
  }

  public boolean isVerified() {
    return VERIFIED_STATES.contains(this);
  }

  public boolean isUnverified() {
    return UNVERIFIED_STATES.contains(this);
  }
}
