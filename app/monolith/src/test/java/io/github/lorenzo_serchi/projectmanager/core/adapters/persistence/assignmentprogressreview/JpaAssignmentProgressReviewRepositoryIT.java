/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignmentprogressreview;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;

@QuarkusTest
public class JpaAssignmentProgressReviewRepositoryIT extends JpaRepositoryIT {

  // SUT
  @Inject JpaAssignmentProgressReviewRepository progressReviewRepository;
}
