/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers;

import io.quarkiverse.resteasy.problem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.util.Map;
import org.codeberg.lorenzosm.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentException.AssignmentError;
import org.codeberg.lorenzosm.core.domain.model.faq.exceptions.FaqException.FaqError;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException.LabelError;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestException.RequestError;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceException.ResourceError;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceException.SpaceError;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskException.TaskError;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamException.TeamError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
 * FIXME: [portability] this uses a Quarkus specific extension.
 * see: https://quarkus.io/extensions/io.quarkiverse.resteasy-problem/quarkus-resteasy-problem/
 */

/** Mapper for converting domain errors to RFC 9457 compatible {@code problem details}. */
@RequestScoped
public class DefaultDomainErrorMapper implements DomainErrorMapper {

  private static final Logger log = LoggerFactory.getLogger(DefaultDomainErrorMapper.class);
  private static final URI BASE_URL = URI.create("https://example.org/errors");

  // TODO: add all error mappings
  /**
   * Map that associates domain errors to URL paths used to construct the problem {@code type}
   * member.
   *
   * <p>Not including a domain error here will hide it behind the {@code BASE_URL}.
   */
  private static final Map<DomainError, String> ERROR_PATH_MAP =
      Map.ofEntries(
          Map.entry(
              AssignmentError.UNVERIFIED_TEAM_UNASSIGNABLE,
              "assignments/unverified-team-unassignable"),
          Map.entry(
              AssignmentError.DRAFTED_TASK_UNASSIGNABLE, "assignments/drafted-task-unassignable"),
          Map.entry(
              AssignmentError.ASSIGNED_TEAM_UNASSIGNABLE, "assignments/assigned-team-unassignable"),
          Map.entry(
              AssignmentError.ASSIGNED_TASK_UNASSIGNABLE, "assignments/assigned-task-unassignable"),
          Map.entry(
              AssignmentError.ENDED_ASSIGNMENT_UNMODIFIABLE,
              "assignments/ended-assignment-unmodifiable"),
          Map.entry(
              AssignmentError.ACTIVE_ASSIGNMENT_NOT_PUBLISHABLE,
              "assignments/active-assignment-not-publishable"),
          Map.entry(
              AssignmentError.SCORE_NON_MAX_WITH_HONORS, "assignments/non-max-score-with-honors"),
          Map.entry(
              AssignmentError.TASK_AND_TEAM_HAVE_DIFFERENT_SPACE,
              "assignments/task-and-team-have-different-space"),
          Map.entry(
              AssignmentError.TASK_AND_ADVISORS_HAVE_DIFFERENT_SPACE,
              "assignments/task-and-advisors-have-different-space"),
          Map.entry(AssignmentError.ADVISOR_ALREADY_ADDED, "assignments/advisor-already-advising"),
          Map.entry(
              AssignmentError.ADVISOR_ASSIGNMENTS_LIMIT_REACHED,
              "assignments/advisor-assignments-limit-reached"),
          Map.entry(FaqError.LABEL_ALREADY_ASSIGNED, "faqs/label-already-assigned"),
          Map.entry(FaqError.LABEL_LIMIT_REACHED, "faqs/label-limit-reached"),
          Map.entry(
              FaqError.LABEL_AND_FAQ_HAVE_DIFFERENT_SPACE,
              "faqs/label-and-faq-have-different-space"),
          Map.entry(
              LabelError.LABEL_HIERARCHY_CYCLE_DETECTED, "labels/label-hierarchy-cycle-detected"),
          Map.entry(
              LabelError.CANNOT_ADD_CHILD_LABEL_TO_ITSELF,
              "labels/cannot-add-child-label-to-itself"),
          Map.entry(
              LabelError.LABEL_CANNOT_HAVE_MULTIPLE_PARENTS,
              "labels/label-cannot-have-multiple-parents"),
          Map.entry(LabelError.LABEL_COLOR_INVALID_FORMAT, "labels/invalid-color-format"),
          Map.entry(LabelError.TOO_MANY_LABELS_IN_SPACE, "labels/too-many-labels-in-space"),
          Map.entry(
              ResourceError.CANNOT_ADD_CHILD_RESOURCE_TO_ITSELF,
              "resources/cannot-add-child-to-itself"),
          Map.entry(
              ResourceError.RESOURCE_CANNOT_HAVE_MULTIPLE_PARENTS, "resources/multiple-parents"),
          Map.entry(ResourceError.FOLDER_CANNOT_HAVE_DATA, "resources/folder-cannot-have-data"),
          Map.entry(ResourceError.INVALID_RESOURCE_PATH, "resources/invalid-path"),
          Map.entry(ResourceError.INVALID_RESOURCE_NAME, "resources/invalid-name"),
          Map.entry(
              ResourceError.ONLY_A_FOLDER_CAN_HAVE_CHILDREN,
              "resources/only-folder-can-have-children"),
          Map.entry(
              ResourceError.CREATOR_MUST_BE_ASSIGNED_CANDIDATE,
              "resources/creator-must-be-assigned-candidate"),
          Map.entry(RequestError.REQUEST_ALREADY_REVIEWED, "requests/request-already-reviewed"),
          Map.entry(
              RequestError.REASON_OF_DENIAL_IS_MANDATORY, "requests/reason-of-denial-is-mandatory"),
          Map.entry(
              RequestError.TEAM_VERIFICATION_REQUESTABLE_ONLY_BY_LEADER,
              "requests/team-verification-requestable-only-by-leader"),
          Map.entry(RequestError.TEAM_ALREADY_VERIFIED, "requests/team-already-verified"),
          Map.entry(
              RequestError.ASSIGNMENT_PROGRESS_REVIEW_REQUESABLE_ONLY_BY_LEADER_OR_ADVISOR,
              "requests/progress-review-requestable-only-by-leader-or-advisors"),
          Map.entry(
              RequestError.REQUEST_REVIEWABLE_ONLY_BY_ORGANIZER,
              "requests/reviewable-only-by-organizer"),
          Map.entry(
              RequestError.REQUEST_REVIEWABLE_ONLY_BY_TEAM_LEADER,
              "requests/reviewable-only-by-team-leader"),
          Map.entry(
              RequestError.ONLY_DRAFTED_TASK_CREATOR_CAN_REQUEST_ASSIGNMENT,
              "requests/drafted-task-requestable-only-by-task-creator"),
          Map.entry(
              RequestError.ONLY_LEADER_CAN_REQUEST_TASK_ASSIGNMENT,
              "requests/task-requestable-only-by-team-leader"),
          Map.entry(
              RequestError.UNREVIEWABLE_REQUEST_DUE_TO_VIOLATED_INVARIANT,
              "requests/unreviewable-request-due-to-violated-invariant"),
          Map.entry(SpaceError.PASSWORDS_MATCH, "spaces/passwords-match"),
          Map.entry(SpaceError.CANDIDATE_PASSWORD_TOO_WEAK, "spaces/candidate-password-too-weak"),
          Map.entry(SpaceError.CANDIDATE_PASSWORD_TOO_LONG, "spaces/candidate-password-too-long"),
          Map.entry(SpaceError.INVALID_CANDIDATE_PASSWORD, "spaces/candidate-password-invalid"),
          Map.entry(SpaceError.ADVISOR_PASSWORD_TOO_WEAK, "spaces/advisor-password-too-weak"),
          Map.entry(SpaceError.ADVISOR_PASSWORD_TOO_LONG, "spaces/advisor-password-too-long"),
          Map.entry(SpaceError.INVALID_ADVISOR_PASSWORD, "spaces/advisor-password-invalid"),
          Map.entry(TaskError.ASSIGNED_TASK_NOT_MODIFIABLE, "tasks/assigned-task-not-modifiable"),
          Map.entry(
              TaskError.CREATOR_MUST_BE_ORGANIZER_OR_CANDIDATE,
              "tasks/creator-must-be-organizer-or-candidate"),
          Map.entry(
              TaskError.CREATOR_MUST_BELONG_TO_SPACE_OF_TASK,
              "tasks/creator-must-belong-to-space-of-task"),
          Map.entry(
              TaskError.NON_ORGANIZER_CANNOT_CREATE_NON_DRAFTED_TASK,
              "tasks/only-organizer-can-create-non-drafted-task"),
          Map.entry(TaskError.LABEL_ALREADY_ASSIGNED, "tasks/label-already-assigned"),
          Map.entry(TaskError.LABEL_LIMIT_REACHED, "tasks/label-limit-reached"),
          Map.entry(
              TaskError.LABEL_AND_TASK_HAVE_DIFFERENT_SPACE,
              "tasks/label-and-task-have-different-space"),
          Map.entry(
              TeamError.CANNOT_CREATE_TEAM_IN_LOCKED_SPACE,
              "teams/creation-forbidden-in-locked-space"),
          Map.entry(TeamError.CANNOT_JOIN_VERIFIED_TEAM, "teams/cannot-join-verified-team"),
          Map.entry(TeamError.LEADER_CANNOT_LEAVE, "teams/leader-cannot-leave"),
          Map.entry(TeamError.CREATOR_SPACE_ROLE_FORBIDDEN, "teams/creator-space-role-forbidden"),
          Map.entry(TeamError.CANNOT_UNVERIFY_TEAM, "teams/cannot-unverify-team"));

  private final LocalizationService localizationService;

  @Inject
  public DefaultDomainErrorMapper(LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  public @Nonnull HttpProblem toProblem(@Nonnull DomainError domainError, @Nonnull Object... args) {
    final URI problemType = toProblemType(domainError);

    // hides problem detail if problem type equals base url
    final String problemDetail;
    if (!problemType.equals(BASE_URL)) {
      problemDetail = localizationService.getLocalizedMessage(domainError.errorId(), args);
    } else {
      problemDetail = null;
    }

    return Problem.ForbiddenProblem.of(problemDetail, problemType);
  }

  private URI toProblemType(@Nonnull DomainError error) {
    final UriBuilder uriBuilder = UriBuilder.fromUri(BASE_URL);

    final String errorPath = ERROR_PATH_MAP.get(error);
    if (errorPath != null) {
      return uriBuilder.path(errorPath).build();
    } else {
      final String errorId = error.errorId();
      log.warn("No problem type defined for domain error with id '{}'.", errorId);
      return uriBuilder.build();
    }
  }
}
