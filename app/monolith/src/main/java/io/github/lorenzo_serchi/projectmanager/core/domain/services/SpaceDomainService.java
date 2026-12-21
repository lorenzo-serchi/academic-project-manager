/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.PasswordException.PasswordError.TOO_LONG;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpacePreferences;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.PasswordException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class SpaceDomainService {

  private static final int MINIMUM_PASSWORD_STRENGTH = 2;

  private final SpaceRepository spaceRepository;
  private final PasswordHashingService passwordHashingService;
  private final PasswordStrengthEstimator passwordStrengthEstimator;

  @Inject
  public SpaceDomainService(
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull PasswordHashingService passwordHashingService,
      @Nonnull PasswordStrengthEstimator passwordStrengthEstimator) {
    this.spaceRepository = spaceRepository;
    this.passwordHashingService = passwordHashingService;
    this.passwordStrengthEstimator = passwordStrengthEstimator;
  }

  public @Nonnull Space createSpace(
      @Nonnull SpaceName name,
      @Nonnull String candidatePassword,
      @Nonnull String advisorPassword,
      @Nonnull SpaceDescription description,
      boolean locked,
      boolean discoverable,
      @Nonnull SpacePreferences preferences,
      @Nonnull User creator,
      @Nonnull Instant now) {
    // FIXME [clean-architecture] move outside of Domain. This is a Security concern.
    if (candidatePassword.equals(advisorPassword)) {
      throw SpaceException.ofPasswordsShouldNotMatch();
    }

    // FIXME [clean-architecture] move outside of Domain. This is a Security concern.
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

    // FIXME [clean-architecture] move outside of Domain. This is a Security concern.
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

    final Space space =
        SpaceFactory.newSpacebuilder(name, candidatePasswordHash, advisorPasswordHash, creator, now)
            .description(description)
            .locked(locked)
            .discoverable(discoverable)
            .preferences(preferences)
            .build();
    spaceRepository.add(space);

    return space;
  }

  public void changeSpaceName(@Nonnull Space space, @Nonnull SpaceName name) {
    space.changeName(name);
  }

  public void changeSpaceDescription(@Nonnull Space space, @Nonnull SpaceDescription description) {
    space.changeDescription(description);
  }

  public void changeSpaceLockedStatus(@Nonnull Space space, boolean locked) {
    if (locked) {
      space.lock();
    } else {
      space.unlock();
    }
  }

  public void changeSpaceDiscoverableStatus(@Nonnull Space space, boolean discoverable) {
    if (discoverable) {
      space.show();
    } else {
      space.hide();
    }
  }

  public void tombstoneSpace(@Nonnull Space space, @Nonnull Instant now) {
    space.tombstone(now);
  }

  public @Nonnull DomainCapability canChangeCandidatePasswordOfSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.candidatePasswordChange, space);
  }

  public @Nonnull DomainCapability canChangeAdvisorPasswordOfSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.advisorPasswordChange, space);
  }

  public @Nonnull DomainCapability canChangeNameOfSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.nameChange, space);
  }

  public @Nonnull DomainCapability canChangeDescriptionSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.descriptionChange, space);
  }

  public @Nonnull DomainCapability canLockSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.locking, space);
  }

  public @Nonnull DomainCapability canUnlockSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.unLocking, space);
  }

  public @Nonnull DomainCapability canShowSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.showing, space);
  }

  public @Nonnull DomainCapability canHideSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.hiding, space);
  }

  public @Nonnull DomainCapability canTombstoneSpace(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(Space.tombstoning, space);
  }
}
