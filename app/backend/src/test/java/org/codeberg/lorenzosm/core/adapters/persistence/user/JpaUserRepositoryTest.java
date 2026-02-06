/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codeberg.lorenzosm.testsupport.testdata.models.UserModels.USER_MODEL;

import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.persistence.JpaRepositoryTest;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

class JpaUserRepositoryTest extends JpaRepositoryTest {

  JpaUserRepository userRepository;

  @Override
  protected void init() {
    userRepository = RepositoryFactory.jpaUserRepository(em, repositoryConfig);
  }

  @Test
  void persists_a_user() {
    final User user = Instancio.of(USER_MODEL).create();
    userRepository.add(user);

    final User retrievedUser = em.createQuery("""
            SELECT u
            FROM User u
            WHERE u.id = :id
            """, User.class)
        .setParameter("id", user.id())
        .getSingleResult();

    assertThat(retrievedUser).isEqualTo(user);
  }

}
