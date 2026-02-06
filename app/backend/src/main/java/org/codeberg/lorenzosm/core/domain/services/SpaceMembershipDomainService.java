/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberFactory;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberExistsException;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class SpaceMembershipDomainService {

  private final SpaceMemberRepository spaceMemberRepository;
  private final PasswordHashingService passwordHashingService;

  @Inject
  SpaceMembershipDomainService(
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull PasswordHashingService passwordHashingService) {
    this.spaceMemberRepository = spaceMemberRepository;
    this.passwordHashingService = passwordHashingService;
  }

  public @Nonnull SpaceMember createOrganizer(@Nonnull Space space, @Nonnull User user) {
    return SpaceMemberFactory.initializeOrganizer(space, user);
  }

  /**
   * Creates a space member (either candidate or advisor) in the target space from the given user,
   * by verifying the given password is correct.
   *
   * @throws SpaceMemberException on business logic violations.
   */
  public @Nonnull SpaceMember joinSpace(
      @Nonnull Space space,
      @Nonnull User user,
      @Nonnull SpaceRole role,
      @Nullable Integer maxAdvisableTasks,
      @Nonnull String password) {
    if (space.isLocked()) {
      throw SpaceMemberException.ofCannotJoinLockedSpace();
    }
    if (spaceMemberRepository.isMemberOfSpace(user.getUserId(), space.getSpaceId())) {
      throw SpaceMemberExistsException.ofGeneric();
    }

    return switch (role) {
      case ADVISOR -> {
        if (!passwordHashingService.verify(password, space.getAdvisorPasswordHash())) {
          throw SpaceMemberException.ofInvalidPassword();
        }
        yield SpaceMemberFactory.initializeAdvisor(space, user, maxAdvisableTasks);
      }
      case CANDIDATE -> {
        if (!passwordHashingService.verify(password, space.getCandidatePasswordHash())) {
          throw SpaceMemberException.ofInvalidPassword();
        }
        yield SpaceMemberFactory.initializeCandidate(space, user);
      }
      case ORGANIZER -> throw SpaceMemberException.ofInvalidRole();
    };
  }
}
