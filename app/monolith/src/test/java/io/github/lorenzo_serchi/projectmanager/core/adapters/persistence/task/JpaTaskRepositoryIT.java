/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;

@QuarkusTest
public class JpaTaskRepositoryIT extends JpaRepositoryIT {

  // SUT
  @Inject JpaTaskRepository taskRepository;

  // TODO [test] write some tests
}
