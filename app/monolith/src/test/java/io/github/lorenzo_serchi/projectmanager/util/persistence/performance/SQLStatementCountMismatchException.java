/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence.performance;

import jakarta.annotation.Nonnull;

/**
 * Based on Vlad Mihalcea's one from his <a
 * href="https://github.com/vladmihalcea/hypersistence-utils">Hypersistence Utils</a>, adapted to
 * use P6Spy.
 *
 * <p>See his <a
 * href="https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing/">
 * detecting N+1 problems during testing</a> article.
 */
public class SQLStatementCountMismatchException extends RuntimeException {

  private final long expected;
  private final long recorded;

  public SQLStatementCountMismatchException(
      @Nonnull StatementType statementType, long expected, long recorded) {
    super(statementType.toString(expected, recorded));
    this.expected = expected;
    this.recorded = recorded;
  }

  public long getExpected() {
    return expected;
  }

  public long getRecorded() {
    return recorded;
  }
}
