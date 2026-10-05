/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.persistence;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.projectmanager.common.application.util.TransactionUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;

@Transactional
public abstract class JpaRepositoryIT {

  @SuppressWarnings("resource")
  private static final PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:18")
          .withDatabaseName("testdb")
          .withUsername("testuser")
          .withPassword("testpass")
          .withExposedPorts(5432)
          .waitingFor(
              Wait.forSuccessfulCommand("pg_isready -q -U testuser -d testdb -h localhost"));

  static {
    postgres.start();
  }

  @Inject protected EntityManager em;
  @Inject PostgresUtils postgresUtils;
  @Inject TransactionUtils transactionUtils;

  @AfterAll
  static void teardownDb() {
    postgres.stop();
  }

  @BeforeEach
  void setup() {
    // cleanup database
    transactionUtils.runInNewTransaction(() -> postgresUtils.cleanupDatabase());

    // initialize test
    transactionUtils.runInNewTransaction(this::init);

    em.clear();
  }

  /** Callback to run before every test. */
  protected void init() {
    // no-op by default
  }
}
