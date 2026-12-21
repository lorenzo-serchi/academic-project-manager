/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException.SpaceMemberError;

public enum SpaceMemberStatus {
  ACTIVE,
  INACTIVE,
  LEFT;

  static final BiDomainAssertion<SpaceMemberStatus, SpaceMemberStatus> transitioning =
      (status, target, runner) -> {
        // exhaustive switching
        @SuppressWarnings("unused")
        final var ignored =
            switch (status) {
              case ACTIVE ->
                  switch (target) {
                    case ACTIVE -> runner.addException(SpaceMemberException::ofAlreadyActive);
                    case INACTIVE, LEFT -> target;
                  };
              case INACTIVE ->
                  switch (target) {
                    case INACTIVE -> runner.addException(SpaceMemberException::ofAlreadyInactive);
                    case ACTIVE, LEFT -> target;
                  };
              case LEFT ->
                  switch (target) {
                    case LEFT -> runner.addException(SpaceMemberException::ofAlreadyLeft);
                    case ACTIVE, INACTIVE -> target;
                  };
            };
      };

  private static final Set<SpaceMemberStatus> ACTIVE_STATES = Set.of(ACTIVE);
  private static final Set<SpaceMemberStatus> LEFT_STATES = Set.of(LEFT);
  private static final Set<SpaceMemberStatus> NOT_ACTIVE_STATES = negate(ACTIVE_STATES);
  private static final Set<SpaceMemberStatus> NOT_LEFT_STATES = negate(LEFT_STATES);

  private static @Nonnull Set<SpaceMemberStatus> negate(@Nonnull Set<SpaceMemberStatus> states) {
    return Arrays.stream(values()).filter(s -> !states.contains(s)).collect(Collectors.toSet());
  }

  public boolean isActive() {
    return ACTIVE_STATES.contains(this);
  }

  public boolean isNotActive() {
    return NOT_ACTIVE_STATES.contains(this);
  }

  public boolean hasLeft() {
    return LEFT_STATES.contains(this);
  }

  public boolean hasNotLeft() {
    return NOT_LEFT_STATES.contains(this);
  }

  public @Nonnull SpaceMemberStatus transitionTo(@Nonnull SpaceMemberStatus target) {
    transitioning.assertFor(
        this,
        target,
        notThrowingOn(
            SpaceMemberError.ALREADY_ACTIVE,
            SpaceMemberError.ALREADY_INACTIVE,
            SpaceMemberError.ALREADY_LEFT));
    return target;
  }
}
