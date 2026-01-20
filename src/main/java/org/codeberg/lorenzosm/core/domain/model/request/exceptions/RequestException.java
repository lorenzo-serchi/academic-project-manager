/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import java.util.Objects;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class RequestException extends DomainException {

  private final RequestError requestError;
  private DomainException cause;

  private RequestException(@Nonnull RequestError requestError, Serializable... args) {
    super(requestError, args);
    this.requestError = requestError;
  }

  private RequestException(
      @Nonnull RequestError requestError,
      @Nonnull DomainException domainException,
      Serializable... args) {
    super(domainException.domainError(), args);
    this.requestError = requestError;
    this.cause = domainException;
  }

  public static @Nonnull RequestException ofRequestAlreadyReviewed() {
    return new RequestException(RequestError.REQUEST_ALREADY_REVIEWED);
  }

  public static @Nonnull RequestException ofReasonOfDenialIsMandatory() {
    return new RequestException(RequestError.REASON_OF_DENIAL_IS_MANDATORY);
  }

  public static @Nonnull RequestException ofOnlyLeaderCanRequestTeamVerification() {
    return new RequestException(RequestError.TEAM_VERIFICATION_REQUESTABLE_ONLY_BY_LEADER);
  }

  public static @Nonnull RequestException ofTeamAlreadyVerified() {
    return new RequestException(RequestError.TEAM_ALREADY_VERIFIED);
  }

  public static @Nonnull RequestException ofOnlyLeaderOrAdvisorsCanRequestReviews() {
    return new RequestException(
        RequestError.ASSIGNMENT_PROGRESS_REVIEW_REQUESABLE_ONLY_BY_LEADER_OR_ADVISOR);
  }

  public static @Nonnull RequestException ofOnlyOrganizerCanReviewTheRequest() {
    return new RequestException(RequestError.REQUEST_REVIEWABLE_ONLY_BY_ORGANIZER);
  }

  public static @Nonnull RequestException ofOnlyTeamLeaderCanReviewTheRequest() {
    return new RequestException(RequestError.REQUEST_REVIEWABLE_ONLY_BY_TEAM_LEADER);
  }

  public static @Nonnull RequestException ofOnlyLeaderCanRequestTaskAssignment() {
    return new RequestException(RequestError.ONLY_LEADER_CAN_REQUEST_TASK_ASSIGNMENT);
  }

  public static @Nonnull RequestException ofOnlyDraftedTaskCreatorCanRequestAssignment() {
    return new RequestException(RequestError.ONLY_DRAFTED_TASK_CREATOR_CAN_REQUEST_ASSIGNMENT);
  }

  public static @Nonnull RequestException ofUnreviewableRequestDueToViolatedInvariant() {
    return new RequestException(RequestError.UNREVIEWABLE_REQUEST_DUE_TO_VIOLATED_INVARIANT);
  }

  public @Nonnull RequestError requestError() {
    return requestError;
  }

  public @Nonnull DomainException causeNotNull() {
    return Objects.requireNonNull(cause);
  }

  /** Errors that may occur in the context of a request. */
  public enum RequestError implements DomainError {
    REQUEST_ALREADY_REVIEWED("request.already_reviewed"),

    REASON_OF_DENIAL_IS_MANDATORY("request.reason_of_denial_is_mandatory"),

    TEAM_VERIFICATION_REQUESTABLE_ONLY_BY_LEADER(
        "request.team_verification.requestable_only_by_leader"),

    TEAM_ALREADY_VERIFIED("request.team_verification.already_verified"),

    ASSIGNMENT_PROGRESS_REVIEW_REQUESABLE_ONLY_BY_LEADER_OR_ADVISOR(
        "request.assignment_progress_review.requestable_only_by_leader_or_advisor"),

    REQUEST_REVIEWABLE_ONLY_BY_ORGANIZER("request.only_organizer_can_review_request"),

    REQUEST_REVIEWABLE_ONLY_BY_TEAM_LEADER("request.only_team_leader_can_review_request"),

    ONLY_DRAFTED_TASK_CREATOR_CAN_REQUEST_ASSIGNMENT(
        "request.only_drafted_task_creator_can_request_assignment"),

    ONLY_LEADER_CAN_REQUEST_TASK_ASSIGNMENT("request.only_leader_can_request_task_assignment"),

    UNREVIEWABLE_REQUEST_DUE_TO_VIOLATED_INVARIANT(
        "request.unreviewable_request_due_to_violated_invariant");

    private final String errorId;

    RequestError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
