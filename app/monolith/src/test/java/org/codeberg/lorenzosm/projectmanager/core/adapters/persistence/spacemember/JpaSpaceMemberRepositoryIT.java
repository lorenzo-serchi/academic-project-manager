/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.util.persistence.JpaRepositoryIT;

@QuarkusTest
public class JpaSpaceMemberRepositoryIT extends JpaRepositoryIT {

  // SUT
  @Inject JpaSpaceMemberRepository spaceMemberRepository;

  // TODO [test] write some tests
}
