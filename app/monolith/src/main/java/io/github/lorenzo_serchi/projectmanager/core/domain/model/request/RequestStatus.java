/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;

public enum RequestStatus {
  PENDING,
  ACCEPTED,
  DENIED,
  CANCELED;

  static final BiDomainAssertion<RequestStatus, RequestStatus> transitioning =
      (status, target, runner) -> {
        // exhaustive switching
        @SuppressWarnings("unused")
        final var ignored =
            switch (status) {
              case PENDING ->
                  switch (target) {
                    case PENDING -> runner.addException(RequestException.ofAlreadyPending());
                    case ACCEPTED -> target;
                    case DENIED -> target;
                    case CANCELED -> target;
                  };
              case ACCEPTED ->
                  switch (target) {
                    case PENDING ->
                        runner.addException(RequestException.ofInvalidStateTransition());
                    case ACCEPTED -> runner.addException(RequestException.ofAlreadyAccepted());
                    case DENIED, CANCELED ->
                        runner.addException(RequestException.ofAlreadyReviewed());
                  };
              case DENIED ->
                  switch (target) {
                    case PENDING ->
                        runner.addException(RequestException.ofInvalidStateTransition());
                    case DENIED -> runner.addException(RequestException.ofAlreadyDenied());
                    case ACCEPTED, CANCELED ->
                        runner.addException(RequestException.ofAlreadyReviewed());
                  };
              case CANCELED ->
                  switch (target) {
                    case PENDING ->
                        runner.addException(RequestException.ofInvalidStateTransition());
                    case CANCELED -> runner.addException(RequestException.ofAlreadyCanceled());
                    case ACCEPTED, DENIED ->
                        runner.addException(RequestException.ofAlreadyReviewed());
                  };
            };
      };

  private static final Set<RequestStatus> PENDING_STATES = Set.of(PENDING);
  private static final Set<RequestStatus> REVIEWED_STATES = Set.of(ACCEPTED, DENIED);
  private static final Set<RequestStatus> CANCELED_STATES = Set.of(CANCELED);
  private static final Set<RequestStatus> NOT_PENDING_STATES = negate(PENDING_STATES);
  private static final Set<RequestStatus> NOT_REVIEWED_STATES = negate(REVIEWED_STATES);
  private static final Set<RequestStatus> NOT_CANCELED_STATES = negate(CANCELED_STATES);

  private static @Nonnull Set<RequestStatus> negate(@Nonnull Set<RequestStatus> states) {
    return Arrays.stream(values()).filter(s -> !states.contains(s)).collect(Collectors.toSet());
  }

  public static @Nonnull Set<RequestStatus> getPendingStates() {
    return PENDING_STATES;
  }

  public static @Nonnull Set<RequestStatus> getNotPendingStates() {
    return NOT_PENDING_STATES;
  }

  public static @Nonnull Set<RequestStatus> getReviewedStates() {
    return REVIEWED_STATES;
  }

  public static @Nonnull Set<RequestStatus> getNotReviewedStates() {
    return NOT_REVIEWED_STATES;
  }

  public boolean isReviewed() {
    return REVIEWED_STATES.contains(this);
  }
}
