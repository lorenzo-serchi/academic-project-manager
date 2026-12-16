/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.teammember;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.util.persistence.JpaRepositoryIT;

@QuarkusTest
public class JpaTeamMemberRepositoryIT extends JpaRepositoryIT {

  // SUT
  @Inject JpaTeamMemberRepository teamMemberRepository;

  // TODO [test] write some tests
}
