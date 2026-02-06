/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import static org.codeberg.lorenzosm.core.domain.model.space.exceptions.PasswordException.PasswordError.TOO_LONG;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceFactory;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.PasswordException;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceException;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceExistsException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

// FIXME: [Clean Architecture] this should be an adapter to a port.
@Dependent
public class SpaceDomainService {

  private static final int MINIMUM_PASSWORD_STRENGTH = 2;

  private final SpaceRepository spaceRepository;
  private final PasswordHashingService passwordHashingService;
  private final PasswordStrengthEstimator passwordStrengthEstimator;

  @Inject
  SpaceDomainService(
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull PasswordHashingService passwordHashingService,
      @Nonnull PasswordStrengthEstimator passwordStrengthEstimator) {
    this.spaceRepository = spaceRepository;
    this.passwordHashingService = passwordHashingService;
    this.passwordStrengthEstimator = passwordStrengthEstimator;
  }

  /**
   * Creates a new space.
   *
   * <p><Strong>Warning:</Strong> The client is expected to set the organizer for the space.
   *
   * @throws SpaceException on business logic violations.
   * @see Space#setOrganizer(SpaceMember)
   */
  public @Nonnull Space createSpace(
      @Nonnull SpaceName name,
      @Nonnull String candidatePassword,
      @Nonnull String advisorPassword,
      @Nonnull SpaceDescription description,
      boolean locked,
      boolean discoverable) {
    if (spaceRepository.existsByName(name)) {
      throw SpaceExistsException.ofSpaceName(name);
    }
    if (candidatePassword.equals(advisorPassword)) {
      throw SpaceException.ofPasswordsMatch();
    }

    final int candidatePasswordStrength = passwordStrengthEstimator.measure(candidatePassword);
    if (candidatePasswordStrength < MINIMUM_PASSWORD_STRENGTH) {
      throw SpaceException.ofCandidatePasswordTooWeak(
          MINIMUM_PASSWORD_STRENGTH, candidatePasswordStrength);
    }
    final int advisorPasswordStrength = passwordStrengthEstimator.measure(advisorPassword);
    if (advisorPasswordStrength < MINIMUM_PASSWORD_STRENGTH) {
      throw SpaceException.ofAdvisorPasswordTooWeak(
          MINIMUM_PASSWORD_STRENGTH, advisorPasswordStrength);
    }

    final String candidatePasswordHash;
    try {
      candidatePasswordHash = passwordHashingService.hash(candidatePassword);
    } catch (PasswordException e) {
      if (e.errorType() == TOO_LONG) {
        throw SpaceException.ofCandidatePasswordTooLong(
            candidatePassword.length(), e.maxLengthNonNull());
      } else {
        throw SpaceException.ofInvalidCandidatePassword();
      }
    }
    final String advisorPasswordHash;
    try {
      advisorPasswordHash = passwordHashingService.hash(advisorPassword);
    } catch (PasswordException e) {
      if (e.errorType() == TOO_LONG) {
        throw SpaceException.ofAdvisorPasswordTooLong(
            advisorPassword.length(), e.maxLengthNonNull());
      } else {
        throw SpaceException.ofInvalidAdvisorPassword();
      }
    }

    return SpaceFactory.initializeSpace(name, candidatePasswordHash, advisorPasswordHash)
        .description(description)
        .locked(locked)
        .discoverable(discoverable)
        .build();
  }
}
