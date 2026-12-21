/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class RequestException extends DomainException {

  private RequestException(@Nonnull RequestError requestError, Serializable... args) {
    super(requestError, args);
  }

  public static @Nonnull RequestException ofNotFound(@Nonnull RequestIdExt requestId) {
    return new RequestException(RequestError.NOT_FOUND, requestId.toString());
  }

  public static @Nonnull RequestException ofNotFound(@Nonnull String requestIdString) {
    return new RequestException(RequestError.NOT_FOUND, requestIdString);
  }

  public static @Nonnull RequestException ofPendingRequestAlreadyExists() {
    return new RequestException(RequestError.EXISTS_WITH_PENDING_STATUS);
  }

  public static @Nonnull RequestException ofAlreadyReviewed() {
    return new RequestException(RequestError.ALREADY_REVIEWED);
  }

  public static @Nonnull RequestException ofAlreadyPending() {
    return new RequestException(RequestError.ALREADY_PENDING);
  }

  public static @Nonnull RequestException ofAlreadyAccepted() {
    return new RequestException(RequestError.ALREADY_ACCEPTED);
  }

  public static @Nonnull RequestException ofAlreadyDenied() {
    return new RequestException(RequestError.ALREADY_DENIED);
  }

  public static @Nonnull RequestException ofAlreadyCanceled() {
    return new RequestException(RequestError.ALREADY_CANCELED);
  }

  public static @Nonnull RequestException ofInvalidStateTransition() {
    return new RequestException(RequestError.INVALID_STATE_TRANSITION);
  }

  public static @Nonnull RequestException ofTaskAndSpaceMemberHaveDifferentSpace() {
    return new RequestException(RequestError.TASK_AND_SPACE_MEMBER_HAVE_DIFFERENT_SPACE);
  }

  public static @Nonnull RequestException ofSpaceMemberLeadsNoVerifiedAndUnassignedTeamInSpace() {
    return new RequestException(
        RequestError.SPACE_MEMBER_LEADS_NO_VERIFIED_AND_UNASSIGNED_TEAM_IN_SPACE);
  }

  public static @Nonnull RequestException ofOnlyLeaderCanRequestTeamVerification() {
    return new RequestException(RequestError.VERIFICATION_REQUESTABLE_ONLY_BY_LEADER);
  }

  public static @Nonnull RequestException ofOnlyLeaderOrAdvisorsCanRequestReviews() {
    return new RequestException(
        RequestError.PROGRESS_REVIEW_REQUESTABLE_ONLY_BY_LEADER_OR_ADVISORS);
  }

  public static @Nonnull RequestException ofOnlyOrganizerCanReviewTheRequest() {
    return new RequestException(RequestError.REVIEWABLE_ONLY_ORGANIZER);
  }

  public static @Nonnull RequestException ofOnlyTeamLeaderCanReviewTheRequest() {
    return new RequestException(RequestError.REVIEWABLE_ONLY_TEAM_LEADER);
  }

  public static @Nonnull RequestException ofOnlyDraftedTaskCreatorCanRequestAssignment() {
    return new RequestException(RequestError.DRAFTED_TASK_REQUESTABLE_ONLY_BY_CREATOR);
  }

  public static @Nonnull RequestException ofOnlyLeaderCanRequestTaskAssignment() {
    return new RequestException(RequestError.TASK_ASSIGNMENT_REQUESTABLE_ONLY_BY_LEADER);
  }

  /** Errors that may occur in the context of a request. */
  public enum RequestError implements DomainError {
    /** The request could not be found. */
    NOT_FOUND("request.not_found"),

    /** A pending request of the same type already exists. */
    EXISTS_WITH_PENDING_STATUS("request.pending_exists"),

    /** The request has already been reviewed. */
    ALREADY_REVIEWED("request.already_reviewed"),

    /** The request is already pending. */
    ALREADY_PENDING("request.already_pending"),

    /** The request is already accepted. */
    ALREADY_ACCEPTED("request.already_accepted"),

    /** The request is already denied. */
    ALREADY_DENIED("request.already_denied"),

    /** The request is already canceled. */
    ALREADY_CANCELED("request.already_canceled"),

    /** An invalid state transition occurred. */
    INVALID_STATE_TRANSITION("request.invalid_state_transition"),

    /** The task and space member do not belong to the same space. */
    TASK_AND_SPACE_MEMBER_HAVE_DIFFERENT_SPACE(
        "request.task_and_space_member_have_different_space"),

    /** The space member is not a leader of any verified and unassigned team. */
    SPACE_MEMBER_LEADS_NO_VERIFIED_AND_UNASSIGNED_TEAM_IN_SPACE(
        "request.space_member_leads_no_verified_and_unassigned_team_in_space"),

    /** Only the team leader can request verification. */
    VERIFICATION_REQUESTABLE_ONLY_BY_LEADER("request.team_verification.requestable_only_by_leader"),

    /** Only the team leader and the advisors can request an assignment progress review. */
    PROGRESS_REVIEW_REQUESTABLE_ONLY_BY_LEADER_OR_ADVISORS(
        "request.assignment_progress_review.requestable_only_by_leader_or_advisors"),

    /** Request is reviewable only by the space organizer. */
    REVIEWABLE_ONLY_ORGANIZER("request.only_organizer_can_review_request"),

    /** Request is reviewable only by the team leader. */
    REVIEWABLE_ONLY_TEAM_LEADER("request.only_team_leader_can_review_request"),

    /** Drafted task can only be requested by its creator. */
    DRAFTED_TASK_REQUESTABLE_ONLY_BY_CREATOR(
        "request.only_drafted_task_creator_can_request_assignment"),

    /** Only a team leader can request a task. */
    TASK_ASSIGNMENT_REQUESTABLE_ONLY_BY_LEADER("request.only_leader_can_request_task_assignment");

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
