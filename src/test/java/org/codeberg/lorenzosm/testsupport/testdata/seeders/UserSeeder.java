/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomBefore;
import static org.codeberg.lorenzosm.testsupport.testdata.models.UserModels.PROFESSOR_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.UserModels.STUDENT_MODEL;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.UserGenerator;
import org.instancio.Instancio;
import org.instancio.Model;
import org.instancio.junit.InstancioExtension;

/**
 * Utility class to create users. Requires a transaction to be active.
 *
 * <p><Strong>Warning:</Strong> The generation is based on the random seed set by Instancio. For
 * reproducibility during JUnit tests it is suggested to use this alongside Instancio's JUnit
 * extension: {@link InstancioExtension}.
 */
@Dependent
public class UserSeeder {

  private static final int DEFAULT_USER_COUNT = 5;
  private final UserRepository userRepository;
  private int userCount;

  @Inject
  UserSeeder(@Nonnull EntityManagerFactory emf, @Nonnull JpaRepositoryConfig repositoryConfig) {
    this(newBuilder(emf.createEntityManager(), repositoryConfig));
  }

  private UserSeeder(Builder builder) {
    userRepository = builder.userRepository;
    userCount = builder.userCount;
  }

  public static Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  public int getUserCount() {
    return userCount;
  }

  public void setUserCount(int userCount) {
    this.userCount = userCount;
  }

  /** Creates (and persists) a user from the given model. */
  public User createUser(@Nonnull Model<User> userModel) {
    final User user = UserGenerator.generateUser(userModel);
    userRepository.add(user);
    return user;
  }

  /**
   * Creates (and persists) a user with professor role, with creation date before the given
   * {@code cutoff} date.
   */
  public User createProfessorBeforeCutoff(@Nonnull Instant cutoff) {
    final User professor = UserGenerator.generateUser(
        Instancio.of(PROFESSOR_MODEL)
            .supply(field(User::getCreatedAt), random -> randomBefore(cutoff))
            .toModel());
    userRepository.add(professor);
    return professor;
  }

  /** Creates (and persists) a user with student role. */
  public User createStudent() {
    final User student = UserGenerator.generateUser(STUDENT_MODEL);
    userRepository.add(student);
    return student;
  }

  /** Creates (and persists) {@code userCount} number of users with student role. */
  public Set<User> createStudents(int userCount) {
    final Set<User> students = UserGenerator.generateUsers(STUDENT_MODEL, userCount);
    userRepository.addAll(students);
    return students;
  }

  public static final class Builder {

    private final UserRepository userRepository;
    private int userCount = DEFAULT_USER_COUNT;

    private Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      this.userRepository = RepositoryFactory.userRepository(em, repositoryConfig);
    }

    public Builder userCount(int userCount) {
      this.userCount = userCount;
      return this;
    }

    public UserSeeder build() {
      return new UserSeeder(this);
    }
  }
}
