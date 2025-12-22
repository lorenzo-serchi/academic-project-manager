/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class SpaceException extends DomainException {

  @Serial private static final long serialVersionUID = -7945349932932016612L;

  private SpaceException(@Nonnull SpaceError spaceError, Serializable... args) {
    super(spaceError, args);
  }

  public static SpaceException ofPasswordsMatch() {
    return new SpaceException(SpaceError.PASSWORDS_MATCH);
  }

  public static SpaceException ofCandidatePasswordTooWeak(
      int minimumPasswordStrength, int candidatePasswordStrength) {
    return new SpaceException(
        SpaceError.CANDIDATE_PASSWORD_TOO_WEAK, candidatePasswordStrength, minimumPasswordStrength);
  }

  public static SpaceException ofCandidatePasswordTooLong(int length, int maximum) {
    return new SpaceException(SpaceError.CANDIDATE_PASSWORD_TOO_LONG, length, maximum);
  }

  public static SpaceException ofInvalidCandidatePassword() {
    return new SpaceException(SpaceError.INVALID_CANDIDATE_PASSWORD);
  }

  public static SpaceException ofAdvisorPasswordTooWeak(
      int minimumPasswordStrength, int advisorPasswordStrength) {
    return new SpaceException(
        SpaceError.ADVISOR_PASSWORD_TOO_WEAK, advisorPasswordStrength, minimumPasswordStrength);
  }

  public static SpaceException ofAdvisorPasswordTooLong(int length, int maximum) {
    return new SpaceException(SpaceError.ADVISOR_PASSWORD_TOO_LONG, length, maximum);
  }

  public static SpaceException ofInvalidAdvisorPassword() {
    return new SpaceException(SpaceError.INVALID_ADVISOR_PASSWORD);
  }

  /** Errors that may occur in the context of a space. */
  public enum SpaceError implements DomainError {
    /** Advisor and candidate passwords cannot match. */
    PASSWORDS_MATCH("space.passwords.match"),

    /** Candidate password has insufficient strength. */
    CANDIDATE_PASSWORD_TOO_WEAK("space.candidate.password.too.weak"),

    /** Candidate password is too long. */
    CANDIDATE_PASSWORD_TOO_LONG("space.candidate.password.too.long"),

    /** Candidate password has an invalid format. */
    INVALID_CANDIDATE_PASSWORD("space.candidate.password.invalid"),

    /** Advisor password has insufficient strength. */
    ADVISOR_PASSWORD_TOO_WEAK("space.advisor.password.too.weak"),

    /** Advisor password is too long. */
    ADVISOR_PASSWORD_TOO_LONG("space.advisor.password.too.long"),

    /** Advisor password has an invalid format. */
    INVALID_ADVISOR_PASSWORD("space.advisor.password.invalid");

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
