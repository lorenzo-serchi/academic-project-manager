/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */


package org.codeberg.lorenzosm.testsupport.persistence.performance;

/**
 * Based on Vlad Mihalcea's one from his
 * <a href="https://github.com/vladmihalcea/hypersistence-utils">Hypersistence Utils</a>, adapted
 * to use P6Spy.
 * <p>
 * See his <a href="https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing/">
 * detecting N+1 problems during testing</a> article.
 */
public enum StatementType {
  SELECT {
    @Override
    protected long recordedCount() {
      return P6SpyStatementCountListener.getSelects();
    }
  },
  INSERT {
    @Override
    protected long recordedCount() {
      return P6SpyStatementCountListener.getInserts();
    }
  },
  UPDATE {
    @Override
    protected long recordedCount() {
      return P6SpyStatementCountListener.getUpdates();
    }
  },
  DELETE {
    @Override
    protected long recordedCount() {
      return P6SpyStatementCountListener.getDeletes();
    }
  },
  TOTAL {
    @Override
    protected long recordedCount() {
      return P6SpyStatementCountListener.getTotal();
    }

    @Override
    protected String toString(long expectedCount, long recordedCount) {
      return String.format(
          "Expected a total of [%d] statement(s) but recorded [%d] instead!",
          expectedCount,
          recordedCount
      );
    }
  };

  protected abstract long recordedCount();

  protected String toString(long expectedCount, long recordedCount) {
    return String.format(
        "Expected [%d] %s statement%s but recorded [%d] instead!",
        expectedCount,
        name(),
        expectedCount > 1 ? "s" : "",
        recordedCount
    );
  }

  void validate(long expectedCount) {
    long recordedCount = recordedCount();
    if (expectedCount != recordedCount) {
      throw new SQLStatementCountMismatchException(
          this,
          expectedCount,
          recordedCount
      );
    }
  }
}

