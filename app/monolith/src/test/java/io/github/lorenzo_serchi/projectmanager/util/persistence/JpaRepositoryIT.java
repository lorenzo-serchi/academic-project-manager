/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.github.lorenzo_serchi.projectmanager.util.SeededTest;
import org.junit.jupiter.api.BeforeEach;

public abstract class JpaRepositoryIT extends SeededTest {

  @Inject PostgresUtils postgresUtils;

  @BeforeEach
  @Transactional
  public void cleanupDatabase() {
    postgresUtils.cleanupDatabase();
  }
}
