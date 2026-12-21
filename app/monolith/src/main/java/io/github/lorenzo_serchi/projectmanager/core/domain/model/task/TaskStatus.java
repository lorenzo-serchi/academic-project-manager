/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException.TaskError;

public enum TaskStatus {
  DRAFTED,
  AVAILABLE,
  ASSIGNED;

  static final BiDomainAssertion<TaskStatus, TaskStatus> transitioning =
      (status, target, runner) -> {
        // exhaustive switching
        @SuppressWarnings("unused")
        final var ignored =
            switch (status) {
              case DRAFTED ->
                  switch (target) {
                    case DRAFTED -> runner.addException(TaskException::ofAlreadyDrafted);
                    case AVAILABLE -> target;
                    case ASSIGNED -> runner.addException(TaskException::ofDraftedTaskNotAssignable);
                  };
              case AVAILABLE ->
                  switch (target) {
                    case DRAFTED -> target;
                    case AVAILABLE -> runner.addException(TaskException::ofAlreadyAvailable);
                    case ASSIGNED -> target;
                  };
              case ASSIGNED ->
                  switch (target) {
                    case DRAFTED -> target;
                    case AVAILABLE -> target;
                    case ASSIGNED -> runner.addException(TaskException::ofAlreadyAssigned);
                  };
            };
      };

  private static final Set<TaskStatus> DRAFTED_STATES = Set.of(DRAFTED);
  private static final Set<TaskStatus> AVAILABLE_STATES = Set.of(AVAILABLE);
  private static final Set<TaskStatus> ASSIGNED_STATES = Set.of(ASSIGNED);
  private static final Set<TaskStatus> NOT_DRAFTED_STATES = negate(DRAFTED_STATES);
  private static final Set<TaskStatus> NOT_AVAILABLE_STATES = negate(AVAILABLE_STATES);
  private static final Set<TaskStatus> NOT_ASSIGNED_STATES = negate(ASSIGNED_STATES);

  private static @Nonnull Set<TaskStatus> negate(@Nonnull Set<TaskStatus> states) {
    return Arrays.stream(values()).filter(s -> !states.contains(s)).collect(Collectors.toSet());
  }

  public static @Nonnull Set<TaskStatus> getDraftedStates() {
    return DRAFTED_STATES;
  }

  public static @Nonnull Set<TaskStatus> getUndraftedStates() {
    return NOT_DRAFTED_STATES;
  }

  public static @Nonnull Set<TaskStatus> getAssignedStates() {
    return ASSIGNED_STATES;
  }

  public static @Nonnull Set<TaskStatus> getUnassignedStates() {
    return NOT_ASSIGNED_STATES;
  }

  public @Nonnull TaskStatus transitionTo(@Nonnull TaskStatus target) {
    transitioning.assertFor(
        this,
        target,
        notThrowingOn(
            TaskError.ALREADY_DRAFTED, TaskError.ALREADY_AVAILABLE, TaskError.ALREADY_ASSIGNED));
    return target;
  }

  public boolean isDrafted() {
    return DRAFTED_STATES.contains(this);
  }

  public boolean isNotDrafted() {
    return NOT_DRAFTED_STATES.contains(this);
  }

  public boolean isAvailable() {
    return AVAILABLE_STATES.contains(this);
  }

  public boolean isNotAvailable() {
    return NOT_AVAILABLE_STATES.contains(this);
  }

  public boolean isAssigned() {
    return ASSIGNED_STATES.contains(this);
  }

  public boolean isNotAssigned() {
    return NOT_ASSIGNED_STATES.contains(this);
  }
}
