/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;


import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.SpaceMemberGenerator;
import org.instancio.junit.InstancioExtension;

/**
 * Utility class to create space members. Requires a transaction to be active.
 *
 * <p><Strong>Warning:</Strong> The generation is based on the random seed set by Instancio. For
 * reproducibility during JUnit tests it is suggested to use this alongside Instancio's JUnit
 * extension: {@link InstancioExtension}.
 */
@Dependent
public class SpaceMemberSeeder {

  private static final int DEFAULT_SPACE_MEMBER_COUNT = 40;
  private final UserSeeder userSeeder;
  private final int spaceMemberCount;
  private final SpaceMemberRepository spaceMemberRepository;
  private final JpaRepositoryConfig repositoryConfig;

  @Inject
  SpaceMemberSeeder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    this(newBuilder(em, repositoryConfig));
  }

  private SpaceMemberSeeder(@Nonnull Builder builder) {
    this.userSeeder = builder.userSeeder;
    this.spaceMemberCount = builder.spaceMemberCount;
    this.spaceMemberRepository = builder.spaceMemberRepository;
    this.repositoryConfig = builder.repositoryConfig;
  }

  public static Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  public int getJdbcBatchSize() {
    return repositoryConfig.jdbcBatchSize();
  }

  /** Creates (and persists) {@code count} number of advisors or candidates in the given space. */
  public @Nonnull Set<SpaceMember> createSpaceMembers(
      @Nonnull Space space,
      boolean advisor,
      int count) {
    final Set<User> students = userSeeder.createStudents(count);
    final Set<SpaceMember> advisors =
        students.stream()
            .map(student ->
                SpaceMemberGenerator.generateAdvisorOrCandidate(space, student, advisor))
            .collect(Collectors.toSet());
    spaceMemberRepository.addAll(advisors);
    return advisors;
  }

  /** Creates (and persists) advisors and candidates in the given space. */
  public @Nonnull Set<SpaceMember> createSpaceMembers(@Nonnull Space space, boolean advisor) {
    return createSpaceMembers(space, advisor, spaceMemberCount);
  }

  /** Creates (and persists) a space member in the given space with the given role. */
  public @Nonnull SpaceMember createSpaceMember(@Nonnull Space space, boolean advisor) {
    final User student = userSeeder.createStudent();
    final SpaceMember spaceMember =
        SpaceMemberGenerator.generateAdvisorOrCandidate(space, student, advisor);
    spaceMemberRepository.add(spaceMember);
    return spaceMember;
  }

  /** Creates (and persists) a random advisor or candidate in the given space. */
  public @Nonnull SpaceMember createSpaceMember(@Nonnull Space space) {
    final User student = userSeeder.createStudent();
    final SpaceMember spaceMember =
        SpaceMemberGenerator.generateAdvisorOrCandidate(space, student);
    spaceMemberRepository.add(spaceMember);
    return spaceMember;
  }

  /** Creates (and persists) a random number of advisors or candidates for the given spaces. */
  public @Nonnull Set<SpaceMember> createSpaceMembers(@Nonnull Set<Space> spaces) {
    final Set<User> students = userSeeder.createStudents(spaceMemberCount);
    final Set<SpaceMember> spaceMembers =
        students.stream()
            .map(student ->
                SpaceMemberGenerator.generateAdvisorOrCandidate(spaces, student))
            .flatMap(Collection::stream)
            .collect(Collectors.toSet());
    spaceMemberRepository.addAll(spaceMembers);
    return spaceMembers;
  }

  /**
   * Creates (and persists) an advisor or candidate for the given student in each of the given
   * spaces.
   */
  public @Nonnull Set<SpaceMember> createSpaceMembers(
      @Nonnull Set<Space> spaces, @Nonnull User student) {
    final Set<SpaceMember> advisorOrCandidates = new HashSet<>();
    for (Space space : spaces) {
      final SpaceMember advisorOrCandidate =
          SpaceMemberGenerator.generateAdvisorOrCandidate(space, student);
      advisorOrCandidates.add(advisorOrCandidate);
    }
    spaceMemberRepository.addAll(advisorOrCandidates);
    return advisorOrCandidates;
  }

  public static final class Builder {

    private final UserSeeder userSeeder;
    private final SpaceMemberRepository spaceMemberRepository;
    private final JpaRepositoryConfig repositoryConfig;
    private int spaceMemberCount = DEFAULT_SPACE_MEMBER_COUNT;

    private Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      userSeeder = UserSeeder.newBuilder(em, repositoryConfig).build();
      spaceMemberRepository = RepositoryFactory.spaceMemberRepository(em, repositoryConfig);
      this.repositoryConfig = repositoryConfig;
    }

    public Builder spaceMemberCount(int spaceMemberCount) {
      this.spaceMemberCount = spaceMemberCount;
      return this;
    }

    public SpaceMemberSeeder build() {
      return new SpaceMemberSeeder(this);
    }
  }
}
