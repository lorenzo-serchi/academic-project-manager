/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class SpaceMemberException extends DomainException {

  private SpaceMemberException(@Nonnull SpaceMemberError spaceMemberError, Serializable... args) {
    super(spaceMemberError, args);
  }

  public static @Nonnull SpaceMemberException ofNotFound(@Nonnull SpaceMemberIdExt spaceMemberId) {
    return new SpaceMemberException(SpaceMemberError.NOT_FOUND, spaceMemberId.toString());
  }

  public static @Nonnull SpaceMemberException ofNotFound(@Nonnull String spaceMemberIdString) {
    return new SpaceMemberException(SpaceMemberError.NOT_FOUND, spaceMemberIdString);
  }

  public static @Nonnull SpaceMemberException ofNotFoundForUser(@Nonnull UserIdExt userId) {
    return new SpaceMemberException(SpaceMemberError.NOT_FOUND_FOR_USER, userId.toString());
  }

  public static @Nonnull SpaceMemberException ofNotFound() {
    return new SpaceMemberException(SpaceMemberError.NOT_FOUND);
  }

  public static @Nonnull SpaceMemberException ofUserAlreadyJoined() {
    return new SpaceMemberException(SpaceMemberError.EXISTS_WITH_USER);
  }

  public static @Nonnull SpaceMemberException ofAlreadyActive() {
    return new SpaceMemberException(SpaceMemberError.ALREADY_ACTIVE);
  }

  public static @Nonnull SpaceMemberException ofAlreadyInactive() {
    return new SpaceMemberException(SpaceMemberError.ALREADY_INACTIVE);
  }

  public static @Nonnull SpaceMemberException ofAlreadyLeft() {
    return new SpaceMemberException(SpaceMemberError.ALREADY_LEFT);
  }

  public static @Nonnull SpaceMemberException ofHasNotLeft() {
    return new SpaceMemberException(SpaceMemberError.HAS_NOT_LEFT);
  }

  public static @Nonnull SpaceMemberException ofActiveCannotLeave() {
    return new SpaceMemberException(SpaceMemberError.ACTIVE_CANNOT_LEAVE);
  }

  public static @Nonnull SpaceMemberException ofCannotJoinLockedSpace() {
    return new SpaceMemberException(SpaceMemberError.NOT_CREATABLE_IN_LOCKED_SPACE);
  }

  public static @Nonnull SpaceMemberException ofNotCreatableDueToInvalidPassword() {
    return new SpaceMemberException(SpaceMemberError.NOT_CREATABLE_PASSWORD_INVALID);
  }

  public static @Nonnull SpaceMemberException ofNotCreatableDueToInvalidRole() {
    return new SpaceMemberException(SpaceMemberError.NOT_CREATABLE_INVALID_ROLE);
  }

  public static @Nonnull SpaceMemberException ofOnlyAdvisorsCanAdvise() {
    return new SpaceMemberException(SpaceMemberError.ONLY_ADVISORS_CAN_ADVISE);
  }

  public static @Nonnull SpaceMemberException ofActiveAdvisoriesLimitTooLow(
      int activeAdvisoriesLimit, int activeAdvisoriesCount) {
    return new SpaceMemberException(
        SpaceMemberError.ACTIVE_ADVISORIES_LIMIT_TOO_LOW,
        activeAdvisoriesLimit,
        activeAdvisoriesCount);
  }

  public static @Nonnull SpaceMemberException ofActiveAdvisoriesLimitReached(
      @Nonnull SpaceMember advisor, int activeAdvisoriesLimit) {
    return new SpaceMemberException(
        SpaceMemberError.ACTIVE_ADVISORIES_LIMIT_REACHED,
        advisor.getSpaceMemberId().toString(),
        activeAdvisoriesLimit);
  }

  public static @Nonnull SpaceMemberException ofOrganizerCannotLeave() {
    return new SpaceMemberException(SpaceMemberError.ORGANIZER_CANNOT_LEAVE);
  }

  /** Errors that may occur in the context of a space member. */
  public enum SpaceMemberError implements DomainError {
    /** The space member could not be found. */
    NOT_FOUND("space_member.not_found"),

    /** The space member for a user could not be found. */
    NOT_FOUND_FOR_USER("space_member.not_found_for_user"),

    /** A space member could not be found. */
    NOT_FOUND_NO_KEY("space_member.not_found_no_key"),

    /** A user is already a member of a space. */
    EXISTS_WITH_USER("space_member.user_is_already_a_member"),

    /** The space member is already active. */
    ALREADY_ACTIVE("space_member.already_active"),

    /** The space member is already inactive. */
    ALREADY_INACTIVE("space_member.already_inactive"),

    /** The space member already left the space. */
    ALREADY_LEFT("space_member.already_left"),

    /** The space member has not left the space. */
    HAS_NOT_LEFT("space_member.has_not_left"),

    /** An active space member cannot leave the space. */
    ACTIVE_CANNOT_LEAVE("space_member.active.cannot_leave"),

    /** A space member cannot be created in a locked space. */
    NOT_CREATABLE_IN_LOCKED_SPACE("space_member.not_creatable_in_locked_space"),

    /** The password given to create a new space member was invalid for the given role. */
    NOT_CREATABLE_PASSWORD_INVALID("space_member.not_creatable_due_to_invalid_password"),

    /** Cannot create a space member with the provided role. */
    NOT_CREATABLE_INVALID_ROLE("space_member.not_creatable_due_to_invalid_role"),

    /** Only space members with the advisor role can advise assignments. */
    ONLY_ADVISORS_CAN_ADVISE("space_member.only_advisors_can_advise"),

    /**
     * The limit to active advisories set by an advisor would result in being strictly smaller than
     * the active advisories as a result of the performed action.
     */
    ACTIVE_ADVISORIES_LIMIT_TOO_LOW("space_member.active_advisories_limit_too_low"),

    /** Maximum active advisories limit has been reached. */
    ACTIVE_ADVISORIES_LIMIT_REACHED("space_member.active_advisories_limit_reached"),

    /** Maximum active advisories limit has been reached. */
    ACTIVE_ADVISORIES_LIMIT_REACHED_NO_VALUE(
        "space_member.active_advisories_limit_reached_no_value"),

    /** An organizer cannot leave their space. */
    ORGANIZER_CANNOT_LEAVE("space_member.organizer_cannot_leave");

    private final String errorId;

    SpaceMemberError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
