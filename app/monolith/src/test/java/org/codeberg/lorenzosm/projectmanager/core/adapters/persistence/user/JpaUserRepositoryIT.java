/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.user;

import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.UserGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.UserModel;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestTransaction
class JpaUserRepositoryIT {

  @Inject EntityManager em;
  @Inject UserGenerator userGenerator;

  // SUT
  @Inject JpaUserRepository userRepository;

  @Test
  void persists_a_user() {
    // Given
    final User user = userGenerator.generateUser(UserModel.ofDefault());
    userRepository.add(user);

    // When
    final User retrievedUser =
        em.createQuery(
                """
                SELECT u
                FROM User u
                WHERE u.id = :id
                """,
                User.class)
            .setParameter("id", user.getIdNonNull())
            .getSingleResult();

    // Then
    assertThat(retrievedUser).isEqualTo(user);
  }
}
