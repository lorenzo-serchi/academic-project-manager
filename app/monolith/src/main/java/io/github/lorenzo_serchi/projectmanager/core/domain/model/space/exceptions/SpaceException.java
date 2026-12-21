/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;

public class SpaceException extends DomainException {

  private SpaceException(@Nonnull SpaceError spaceError, Serializable... args) {
    super(spaceError, args);
  }

  public static @Nonnull SpaceException ofNotFound(@Nonnull SpaceIdExt spaceId) {
    return new SpaceException(SpaceError.NOT_FOUND, spaceId.toString());
  }

  public static @Nonnull SpaceException ofNotFound(@Nonnull String spaceIdString) {
    return new SpaceException(SpaceError.NOT_FOUND, spaceIdString);
  }

  public static @Nonnull SpaceException ofExistsWithName() {
    return new SpaceException(SpaceError.EXISTS_WITH_NAME);
  }

  public static @Nonnull SpaceException ofAlreadyTombstoned() {
    return new SpaceException(SpaceError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull SpaceException ofAlreadyLocked() {
    return new SpaceException(SpaceError.ALREADY_LOCKED);
  }

  public static @Nonnull SpaceException ofAlreadyUnlocked() {
    return new SpaceException(SpaceError.ALREADY_UNLOCKED);
  }

  public static @Nonnull SpaceException ofAlreadyDiscoverable() {
    return new SpaceException(SpaceError.ALREADY_DISCOVERABLE);
  }

  public static @Nonnull SpaceException ofAlreadyHidden() {
    return new SpaceException(SpaceError.ALREADY_HIDDEN);
  }

  public static @Nonnull SpaceException ofPasswordsShouldNotMatch() {
    return new SpaceException(SpaceError.PASSWORDS_MATCH);
  }

  public static @Nonnull SpaceException ofCandidatePasswordTooWeak(
      int minimumPasswordStrength, int candidatePasswordStrength) {
    return new SpaceException(
        SpaceError.CANDIDATE_PASSWORD_TOO_WEAK, minimumPasswordStrength, candidatePasswordStrength);
  }

  public static @Nonnull SpaceException ofCandidatePasswordTooLong(int length, int maximum) {
    return new SpaceException(SpaceError.CANDIDATE_PASSWORD_TOO_LONG, length, maximum);
  }

  public static @Nonnull SpaceException ofInvalidCandidatePassword() {
    return new SpaceException(SpaceError.INVALID_CANDIDATE_PASSWORD);
  }

  public static @Nonnull SpaceException ofAdvisorPasswordTooWeak(
      int minimumPasswordStrength, int advisorPasswordStrength) {
    return new SpaceException(
        SpaceError.ADVISOR_PASSWORD_TOO_WEAK, minimumPasswordStrength, advisorPasswordStrength);
  }

  public static @Nonnull SpaceException ofAdvisorPasswordTooLong(int length, int maximum) {
    return new SpaceException(SpaceError.ADVISOR_PASSWORD_TOO_LONG, length, maximum);
  }

  public static @Nonnull SpaceException ofInvalidAdvisorPassword() {
    return new SpaceException(SpaceError.INVALID_ADVISOR_PASSWORD);
  }

  public static @Nonnull SpaceException ofTaskProposalsNotAllowedInSpace() {
    return new SpaceException(SpaceError.TASK_PROPOSALS_NOT_ALLOWED_IN_SPACE);
  }

  public static @Nonnull SpaceException ofStatisticLimitReached(
      @Nonnull SpaceStatisticType type, int limit) {
    return switch (type) {
      case ANNOUNCEMENTS -> ofAnnouncementsLimitReached(limit);
      case LABELS -> ofLabelsLimitReached(limit);
      case MEMBERS -> ofMembersLimitReached(limit);
      case DRAFTED_FAQS, NOT_DRAFTED_FAQS, TOTAL_FAQS -> ofFaqsLimitReached(limit);
      case DRAFTED_TASKS, AVAILABLE_TASKS, REQUESTED_TASKS, ASSIGNED_TASKS, TOTAL_TASKS ->
          ofTasksLimitReached(limit);
      case UNVERIFIED_TEAMS, VERIFIED_TEAMS, ACTIVE_TEAMS, RETIRED_TEAMS, TOTAL_TEAMS ->
          ofTeamsLimitReached(limit);
      case ACTIVE_ASSIGNMENTS, ARCHIVED_ASSIGNMENTS, PUBLISHED_ASSIGNMENTS, TOTAL_ASSIGNMENTS ->
          ofAssignmentsLimitReached(limit);
    };
  }

  public static @Nonnull SpaceException ofAnnouncementsLimitReached(int maxAnnouncements) {
    return new SpaceException(SpaceError.ANNOUNCEMENTS_LIMIT_REACHED, maxAnnouncements);
  }

  public static @Nonnull SpaceException ofLabelsLimitReached(int maxLabels) {
    return new SpaceException(SpaceError.LABELS_LIMIT_REACHED, maxLabels);
  }

  public static @Nonnull SpaceException ofMembersLimitReached(int maxSpaceMembers) {
    return new SpaceException(SpaceError.MEMBERS_LIMIT_REACHED, maxSpaceMembers);
  }

  public static @Nonnull SpaceException ofFaqsLimitReached(int maxFaqs) {
    return new SpaceException(SpaceError.FAQS_LIMIT_REACHED, maxFaqs);
  }

  public static @Nonnull SpaceException ofTasksLimitReached(int maxTasks) {
    return new SpaceException(SpaceError.TASKS_LIMIT_REACHED, maxTasks);
  }

  public static @Nonnull SpaceException ofTeamsLimitReached(int maxTeams) {
    return new SpaceException(SpaceError.TEAMS_LIMIT_REACHED, maxTeams);
  }

  public static @Nonnull SpaceException ofAssignmentsLimitReached(int maxAssignments) {
    return new SpaceException(SpaceError.ASSIGNMENTS_LIMIT_REACHED, maxAssignments);
  }

  /** Errors that may occur in the context of a space. */
  public enum SpaceError implements DomainError {
    /** The space could not be found. */
    NOT_FOUND("space.not_found"),

    /** A space with the provided name already exists. */
    EXISTS_WITH_NAME("space.exists_with_name"),

    /** The space is already tombstoned. */
    ALREADY_TOMBSTONED("space.already_tombstoned"),

    /** The space is already locked. */
    ALREADY_LOCKED("space.already_locked"),

    /** The space is already unlocked. */
    ALREADY_UNLOCKED("space.already_unlocked"),

    /** The space is already discoverable. */
    ALREADY_DISCOVERABLE("space.already_discoverable"),

    /** The space is already hidden. */
    ALREADY_HIDDEN("space.already_hidden"),

    /** Advisor and candidate passwords were the same. */
    PASSWORDS_MATCH("space.passwords_match"),

    /** Candidate password has insufficient strength. */
    CANDIDATE_PASSWORD_TOO_WEAK("space.candidate_password_too_weak"),

    /** Candidate password is too long. */
    CANDIDATE_PASSWORD_TOO_LONG("space.candidate_password_too_long"),

    /** Candidate password has an invalid format. */
    INVALID_CANDIDATE_PASSWORD("space.candidate_password_invalid"),

    /** Advisor password has insufficient strength. */
    ADVISOR_PASSWORD_TOO_WEAK("space.advisor_password_too_weak"),

    /** Advisor password is too long. */
    ADVISOR_PASSWORD_TOO_LONG("space.advisor_password_too_long"),

    /** Advisor password has an invalid format. */
    INVALID_ADVISOR_PASSWORD("space.advisor_password_invalid"),

    /** Task proposals are not allowed in the space. */
    TASK_PROPOSALS_NOT_ALLOWED_IN_SPACE("space.task_proposals_not_allowed_in_space"),

    /** Maximum number of announcements for the space has been reached. */
    ANNOUNCEMENTS_LIMIT_REACHED("space.announcements_limit_reached"),

    /** Maximum number of labels for the space has been reached. */
    LABELS_LIMIT_REACHED("space.labels_limit_reached"),

    /** Maximum number of members for the space has been reached. */
    MEMBERS_LIMIT_REACHED("space.members_limit_reached"),

    /** Maximum number of FAQs for the space has been reached. */
    FAQS_LIMIT_REACHED("space.faqs_limit_reached"),

    /** Maximum number of tasks for the space has been reached. */
    TASKS_LIMIT_REACHED("space.tasks_limit_reached"),

    /** Maximum number of teams for the space has been reached. */
    TEAMS_LIMIT_REACHED("space.teams_limit_reached"),

    /** Maximum number of assignments for the space has been reached. */
    ASSIGNMENTS_LIMIT_REACHED("space.assignments_limit_reached");

    private final String errorId;

    SpaceError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
