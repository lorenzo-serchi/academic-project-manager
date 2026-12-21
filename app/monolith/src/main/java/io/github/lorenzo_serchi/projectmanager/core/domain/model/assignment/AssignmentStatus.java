/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException.AssignmentError;

public enum AssignmentStatus {
  ACTIVE,
  ARCHIVED,
  PUBLISHED;

  static final BiDomainAssertion<AssignmentStatus, AssignmentStatus> transitioning =
      (status, target, runner) -> {
        // exhaustive switching
        @SuppressWarnings("unused")
        final var ignored =
            switch (status) {
              case ACTIVE ->
                  switch (target) {
                    case ACTIVE -> runner.addException(AssignmentException::ofAlreadyActive);
                    case ARCHIVED -> target;
                    case PUBLISHED ->
                        runner.addException(AssignmentException::ofActiveNotPublishable);
                  };
              case ARCHIVED ->
                  switch (target) {
                    case ACTIVE -> target;
                    case ARCHIVED -> runner.addException(AssignmentException::ofAlreadyArchived);
                    case PUBLISHED -> target;
                  };
              case PUBLISHED ->
                  switch (target) {
                    case ACTIVE ->
                        runner.addException(AssignmentException::ofInvalidStateTransition);
                    case ARCHIVED -> target;
                    case PUBLISHED -> runner.addException(AssignmentException::ofAlreadyPublished);
                  };
            };
      };

  private static final Set<AssignmentStatus> PUBLISHED_STATES = Set.of(PUBLISHED);
  private static final Set<AssignmentStatus> ARCHIVED_STATES = Set.of(ARCHIVED, PUBLISHED);
  private static final Set<AssignmentStatus> NOT_PUBLISHED_STATES = negate(PUBLISHED_STATES);
  private static final Set<AssignmentStatus> NOT_ARCHIVED_STATES = negate(ARCHIVED_STATES);

  private static @Nonnull Set<AssignmentStatus> negate(@Nonnull Set<AssignmentStatus> states) {
    return Arrays.stream(values()).filter(s -> !states.contains(s)).collect(Collectors.toSet());
  }

  public static @Nonnull Set<AssignmentStatus> getPublishedStates() {
    return PUBLISHED_STATES;
  }

  public static @Nonnull Set<AssignmentStatus> getNotPublishedStates() {
    return NOT_PUBLISHED_STATES;
  }

  public static @Nonnull Set<AssignmentStatus> getActiveStates() {
    return NOT_ARCHIVED_STATES;
  }

  public static @Nonnull Set<AssignmentStatus> getArchivedStates() {
    return ARCHIVED_STATES;
  }

  public @Nonnull AssignmentStatus transitionTo(@Nonnull AssignmentStatus target) {
    transitioning.assertFor(
        this,
        target,
        notThrowingOn(
            AssignmentError.ALREADY_ACTIVE,
            AssignmentError.ALREADY_ARCHIVED,
            AssignmentError.ALREADY_PUBLISHED));
    return target;
  }

  public boolean isPublished() {
    return PUBLISHED_STATES.contains(this);
  }

  public boolean isNotPublished() {
    return NOT_PUBLISHED_STATES.contains(this);
  }

  public boolean isArchived() {
    return ARCHIVED_STATES.contains(this);
  }

  public boolean isActive() {
    return NOT_ARCHIVED_STATES.contains(this);
  }
}
