/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user;

import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.UserGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import org.junit.jupiter.api.Test;

@QuarkusTest
class JpaUserRepositoryIT extends JpaRepositoryIT {

  // TODO [test] write some tests for UserSpecification

  @Inject TransactionUtils txUtils;
  @Inject EntityManager em;
  @Inject UserGenerator userGenerator;

  // SUT
  @Inject JpaUserRepository userRepository;

  // FIXME [test] put this in an JpaAbstractBasicRepositoryIT
  @Test
  void persists_a_user() {
    // Given
    final User user =
        txUtils.runInNewTransaction(() -> {
          final User u = userGenerator.generateUser(UserModel.ofDefault());
          userRepository.add(u);
          return u;
        });

    // When
    final User retrievedUser =
        txUtils.runInNewTransaction(() ->
            em.createQuery(
                    """
                    SELECT u
                    FROM User u
                    WHERE u.id = :id
                    """,
                    User.class)
                .setParameter("id", user.getIdNonNull())
                .getSingleResult());

    // Then
    assertThat(retrievedUser).isEqualTo(user);
  }
}
