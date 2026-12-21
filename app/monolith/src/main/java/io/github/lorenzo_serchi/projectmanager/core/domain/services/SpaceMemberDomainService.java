/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class SpaceMemberDomainService {

  private final SpaceStatisticRepository spaceStatisticRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final PasswordHashingService passwordHashingService;

  @Inject
  public SpaceMemberDomainService(
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull PasswordHashingService passwordHashingService) {
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.passwordHashingService = passwordHashingService;
  }

  /**
   * Creates a space member (either candidate or advisor) in the target space from the given user,
   * by verifying the given password is correct.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to have the {@link SpaceStatisticType#MEMBERS MEMBERS}
   *       statistic loaded.
   *   <li>0-1 queries are performed.
   * </ul>
   *
   * <strong>Usage note</strong>: {@code space} is expected to already have been persisted.
   *
   * @throws SpaceMemberException on business logic violations.
   */
  public @Nonnull SpaceMember joinSpace(
      @Nonnull Space space,
      @Nonnull User student,
      @Nonnull SpaceRole role,
      @Nullable Integer activeAdvisoriesLimit,
      @Nonnull String password,
      @Nonnull Instant now) {
    getSpaceMemberCreationAssertion().assertFor(space, student);
    final SpaceMember spaceMember =
        switch (role) {
          case ADVISOR -> {
            // FIXME [clean-architecture] move outside of Domain. This is an AuthZ concern.
            if (!passwordHashingService.verify(password, space.getAdvisorPasswordHash())) {
              throw SpaceMemberException.ofNotCreatableDueToInvalidPassword();
            }
            yield SpaceMemberFactory.initializeAdvisor(
                space, student, Objects.requireNonNull(activeAdvisoriesLimit), now);
          }
          case CANDIDATE -> {
            // FIXME [clean-architecture] move outside of Domain. This is an AuthZ concern.
            if (!passwordHashingService.verify(password, space.getCandidatePasswordHash())) {
              throw SpaceMemberException.ofNotCreatableDueToInvalidPassword();
            }
            yield SpaceMemberFactory.initializeCandidate(space, student, now);
          }
          default -> throw SpaceMemberException.ofNotCreatableDueToInvalidRole();
        };
    spaceMemberRepository.add(spaceMember);
    spaceStatisticRepository.onSpaceMemberEvents(space, spaceMember.extractDomainEvents());
    return spaceMember;
  }

  public void rejoinSpace(@Nonnull SpaceMember spaceMember) {
    spaceMember.rejoinSpace();
  }

  public void leaveSpace(@Nonnull SpaceMember spaceMember, @Nonnull Instant now) {
    spaceMember.leaveSpace(now);
  }

  public void changeSpaceMemberAbout(
      @Nonnull SpaceMember spaceMember, @Nullable SpaceMemberAbout about) {
    spaceMember.changeAbout(about);
  }

  public void changeAdvisorActiveAdvisoriesLimit(
      @Nonnull SpaceMember advisor, int maxAdvisableTasks) {
    advisor.changeActiveAdvisoriesLimit(maxAdvisableTasks);
  }

  public @Nonnull DomainCapability canChangeAbout(@Nonnull SpaceMember spaceMember) {
    return DomainCapability.fromDomainAssertion(SpaceMember.aboutChange, spaceMember);
  }

  public @Nonnull DomainCapability canChangeActiveAdvisoriesLimit(
      @Nonnull SpaceMember spaceMember) {
    return DomainCapability.fromDomainAssertion(
        SpaceMember.activeAdvisoriesLimitChange, spaceMember);
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>0-1 queries are performed.
   *   <li>the {@code space} is expected to have the {@link SpaceStatisticType#MEMBERS MEMBERS}
   *       statistic loaded.
   * </ul>
   */
  public @Nonnull DomainCapability canUserJoinSpace(@Nonnull Space space, @Nullable User user) {
    if (user == null) return DomainCapability.ofUnavailable();
    return DomainCapability.fromDomainAssertion(getSpaceMemberCreationAssertion(), space, user);
  }

  public @Nonnull DomainCapability canSpaceMemberRejoinSpace(@Nullable SpaceMember spaceMember) {
    return spaceMember == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(SpaceMember.reJoining, spaceMember);
  }

  public @Nonnull DomainCapability canSpaceMemberLeaveSpace(@Nullable SpaceMember spaceMember) {
    return spaceMember == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(SpaceMember.leaving, spaceMember);
  }

  public @Nonnull DomainCapability canSpaceMemberAdvise(@Nullable SpaceMember spaceMember) {
    return spaceMember == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(SpaceMember.advising, spaceMember);
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to have the {@link SpaceStatisticType#MEMBERS MEMBERS}
   *       statistic loaded.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  private @Nonnull BiDomainAssertion<Space, User> getSpaceMemberCreationAssertion() {
    return (space, user, runner) -> {
      SpaceStatisticType.statisticIncrease.runWith(space, SpaceStatisticType.MEMBERS, runner);
      if (space.isLocked()) {
        runner.addException(SpaceMemberException::ofCannotJoinLockedSpace);
      }
      if (spaceMemberRepository.exists(
          spaceMemberUserIs(user).and(spaceOfTheSpaceMemberIs(space)))) {
        runner.addException(SpaceMemberException::ofUserAlreadyJoined);
      }
    };
  }
}
