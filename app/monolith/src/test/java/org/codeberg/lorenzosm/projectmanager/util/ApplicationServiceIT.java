/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.projectmanager.util.persistence.PostgresUtils;
import org.junit.jupiter.api.BeforeEach;

public abstract class ApplicationServiceIT extends SeededTest {

  @Inject PostgresUtils postgresUtils;

  @BeforeEach
  @Transactional
  public void cleanupDatabase() {
    postgresUtils.cleanupDatabase();
  }
}
