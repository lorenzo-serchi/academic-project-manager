/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.persistence.JpaRepositoryTest;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(InstancioExtension.class)
class JpaTaskRepositoryTest extends JpaRepositoryTest {

  private JpaTaskRepository taskRepository;

  @Override
  protected void init() {
    taskRepository = RepositoryFactory.jpaTaskRepository(em, repositoryConfig);
  }

  // TODO: add some tests
}
