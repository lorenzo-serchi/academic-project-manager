/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence.performance;

import static org.assertj.core.api.Fail.fail;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Status;
import jakarta.transaction.UserTransaction;
import io.github.lorenzo_serchi.projectmanager.util.persistence.PostgresUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Used to test the number of queries performed during an integration test (useful to monitor N+1
 * queries problems). Uses P6Spy to count statements. Largely inspired by Vlad Mihalcea's <a
 * href="https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing">article</a>
 * and the <a href="https://github.com/vladmihalcea/hypersistence-utils">Hypersistence Utils</a>
 * project.
 */
public abstract class QueryEfficiencyIT {

  private static final Logger log = LoggerFactory.getLogger(QueryEfficiencyIT.class);
  @Inject EntityManager em;
  @Inject PostgresUtils postgresUtils;
  @Inject UserTransaction userTransaction;

  protected final void assertQueryCount(@Nonnull StatementType statementType, long expectedCount) {
    try {
      statementType.validate(expectedCount);
    } catch (SQLStatementCountMismatchException e) {
      fail(e.getMessage());
    }
  }

  protected void assertSelectCount(long expectedCount) {
    assertQueryCount(StatementType.SELECT, expectedCount);
  }

  protected void assertInsertCount(long expectedCount) {
    assertQueryCount(StatementType.INSERT, expectedCount);
  }

  protected void assertUpdateCount(long expectedCount) {
    assertQueryCount(StatementType.UPDATE, expectedCount);
  }

  protected void assertDeleteCount(long expectedCount) {
    assertQueryCount(StatementType.DELETE, expectedCount);
  }

  protected void assertStatementCount(long expectedCount) {
    assertQueryCount(StatementType.TOTAL, expectedCount);
  }

  protected void clearContext() {
    em.flush();
    em.clear();
    P6SpyStatementCountListener.clearCounts();
    em.unwrap(Session.class).getSessionFactory().getStatistics().setStatisticsEnabled(true);
    em.unwrap(Session.class).getSessionFactory().getStatistics().clear();
    log.info("=====================================================");
    log.info("================= Capturing Queries =================");
    log.info("=====================================================");
    P6SpyStatementCountListener.enableLogging();
  }

  protected void flushChanges() {
    em.flush();
    em.clear();
    P6SpyStatementCountListener.disableLogging();
    log.info("=====================================================");
    log.info(System.lineSeparator());
    P6SpyStatementCountListener.logSummary();
    log.info(System.lineSeparator());
    printHibernateStatistics();
    em.unwrap(Session.class).getSessionFactory().getStatistics().setStatisticsEnabled(false);
  }

  private void printHibernateStatistics() {
    SessionFactory sessionFactory = em.unwrap(Session.class).getSessionFactory();
    Statistics stats = sessionFactory.getStatistics();

    log.info("=====================================================");
    log.info("=============== Hibernate Statistics ================");
    log.info("=====================================================");
    log.info("Start time: {}", stats.getStart());
    log.info("Session open count: {}", stats.getSessionOpenCount());
    log.info("Session close count: {}", stats.getSessionCloseCount());
    log.info("Flush count: {}", stats.getFlushCount());
    log.info("Connect count: {}", stats.getConnectCount());
    log.info(
        "Transaction count: {} (successful: {})",
        stats.getTransactionCount(),
        stats.getSuccessfulTransactionCount());
    log.info("Prepare statement count: {}", stats.getPrepareStatementCount());

    log.info("--------------- Second-level cache ------------------");
    log.info("Second-level cache put count: {}", stats.getSecondLevelCachePutCount());
    log.info("Second-level cache hit count: {}", stats.getSecondLevelCacheHitCount());
    log.info("Second-level cache miss count: {}", stats.getSecondLevelCacheMissCount());

    log.info("------------------ Query Cache ----------------------");
    log.info("Query cache put count: {}", stats.getQueryCachePutCount());
    log.info("Query cache hit count: {}", stats.getQueryCacheHitCount());
    log.info("Query cache miss count: {}", stats.getQueryCacheMissCount());

    log.info("------------ Entities / Collections -----------------");
    log.info("Entity load count: {}", stats.getEntityLoadCount());
    log.info("Entity fetch count: {}", stats.getEntityFetchCount());
    log.info("Entity insert count: {}", stats.getEntityInsertCount());
    log.info("Entity update count: {}", stats.getEntityUpdateCount());
    log.info("Entity delete count: {}", stats.getEntityDeleteCount());
    log.info(
        "Natural id cache puts: {}, hits: {}, misses: {}",
        stats.getNaturalIdCachePutCount(),
        stats.getNaturalIdCacheHitCount(),
        stats.getNaturalIdCacheMissCount());

    log.info("------------------- Collections ---------------------");
    log.info("Collection load count: {}", stats.getCollectionLoadCount());
    log.info("Collection fetch count: {}", stats.getCollectionFetchCount());
    log.info("Collection update count: {}", stats.getCollectionUpdateCount());
    log.info("Collection remove count: {}", stats.getCollectionRemoveCount());
    log.info("Collection recreate count: {}", stats.getCollectionRecreateCount());

    log.info("--------------------- Queries -----------------------");
    log.info("Query execution count: {}", stats.getQueryExecutionCount());
    log.info("Query cache put count: {}", stats.getQueryCachePutCount());
    log.info("=====================================================");
  }

  @BeforeEach
  void setup() throws Exception {
    // cleanup database
    userTransaction.begin();
    postgresUtils.cleanupDatabase();
    userTransaction.commit();

    em.getEntityManagerFactory().getCache().evictAll();

    userTransaction.begin();
  }

  @AfterEach
  void rollback() throws Exception {
    if (userTransaction.getStatus() == Status.STATUS_ACTIVE) {
      userTransaction.rollback();
    }
  }
}
