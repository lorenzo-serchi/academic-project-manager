/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence.performance;

/**
 * Based on Vlad Mihalcea's one from his <a
 * href="https://github.com/vladmihalcea/hypersistence-utils">Hypersistence Utils</a>, adapted to
 * use P6Spy.
 *
 * <p>See his <a
 * href="https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing/">
 * detecting N+1 problems during testing</a> article.
 */
public final class SQLStatementCountValidator {

  private SQLStatementCountValidator() {
    // This utility class should not be instantiated
  }

  public static void reset() {
    P6SpyStatementCountListener.clearCounts();
  }

  public static void assertSelectCount(int expectedCount) {
    StatementType.SELECT.validate(expectedCount);
  }

  public static void assertInsertCount(int expectedCount) {
    StatementType.INSERT.validate(expectedCount);
  }

  public static void assertUpdateCount(int expectedCount) {
    StatementType.UPDATE.validate(expectedCount);
  }

  public static void assertDeleteCount(int expectedCount) {
    StatementType.DELETE.validate(expectedCount);
  }

  public static void assertTotalCount(int expectedCount) {
    StatementType.TOTAL.validate(expectedCount);
  }
}
