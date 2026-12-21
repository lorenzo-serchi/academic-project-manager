/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topicmessage;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;

@QuarkusTest
public class JpaTopicMessageRepositoryIT extends JpaRepositoryIT {

  // SUT
  @Inject JpaTopicMessageRepository topicMessageRepository;

  // TODO [test] write some tests
}
