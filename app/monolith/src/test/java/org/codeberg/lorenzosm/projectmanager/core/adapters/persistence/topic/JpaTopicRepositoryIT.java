/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.topic;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.util.persistence.JpaRepositoryIT;

@QuarkusTest
public class JpaTopicRepositoryIT extends JpaRepositoryIT {

  // SUT
  @Inject JpaTopicRepository topicRepository;

  // TODO [test] write some tests
}
