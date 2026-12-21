/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence.performance;

import com.p6spy.engine.common.Loggable;
import com.p6spy.engine.common.StatementInformation;
import com.p6spy.engine.event.SimpleJdbcEventListener;
import com.p6spy.engine.logging.Category;
import jakarta.annotation.Nonnull;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * P6Spy logging normally works with ServiceLoader, but that doesn't work in Quarkus. This class
 * bypasses P6Spy logging (and therefore configuration) and wires it directly. The logging is purely
 * to diagnose N+1 query issues.
 *
 * <p>credit to (<a href="https://github.com/jhalliday/quarkus-p6spy/tree/main">jhalliday</a>)
 */
public class P6SpyStatementCountListener extends SimpleJdbcEventListener {

  // TODO [refactor] use a separate statement count holder class
  private static final Logger LOG = LoggerFactory.getLogger(P6SpyStatementCountListener.class);
  private static final ThreadLocal<Long> SELECTS = ThreadLocal.withInitial(() -> 0L);
  private static final ThreadLocal<Long> INSERTS = ThreadLocal.withInitial(() -> 0L);
  private static final ThreadLocal<Long> UPDATES = ThreadLocal.withInitial(() -> 0L);
  private static final ThreadLocal<Long> DELETES = ThreadLocal.withInitial(() -> 0L);
  private static final ThreadLocal<Long> OTHER = ThreadLocal.withInitial(() -> 0L);
  private static final ThreadLocal<BatchInformation> BATCH_INFORMATION =
      ThreadLocal.withInitial(() -> null);
  private static final ThreadLocal<Boolean> LOG_STATEMENTS =
      ThreadLocal.withInitial(() -> Boolean.FALSE);

  public P6SpyStatementCountListener() {
    // JdbcEventListener
    super();
  }

  public static long getSelects() {
    return SELECTS.get();
  }

  public static long getInserts() {
    return INSERTS.get();
  }

  public static long getUpdates() {
    return UPDATES.get();
  }

  public static long getDeletes() {
    return DELETES.get();
  }

  public static long getOther() {
    return OTHER.get();
  }

  public static long getTotal() {
    return getSelects() + getInserts() + getUpdates() + getDeletes() + getOther();
  }

  public static void clearCounts() {
    SELECTS.set(0L);
    INSERTS.set(0L);
    UPDATES.set(0L);
    DELETES.set(0L);
    OTHER.set(0L);
  }

  public static void enableLogging() {
    LOG_STATEMENTS.set(true);
  }

  public static void disableLogging() {
    LOG_STATEMENTS.set(false);
  }

  public static void logSummary() {
    LOG.info("=====================================================");
    LOG.info("============== Statement Count Summary ==============");
    LOG.info("=====================================================");
    LOG.info("SELECTS: {}", SELECTS.get());
    LOG.info("INSERTS: {}", INSERTS.get());
    LOG.info("UPDATES: {}", UPDATES.get());
    LOG.info("DELETES: {}", DELETES.get());
    LOG.info("OTHER: {}", OTHER.get());
    LOG.info("TOTAL: {}", getTotal());
    LOG.info("=====================================================");
  }

  protected static void logElapsed(
      int connectionId,
      long timeElapsedNanos,
      @Nonnull Category category,
      @Nonnull Loggable loggable) {
    long elapsed = TimeUnit.NANOSECONDS.toMillis(timeElapsedNanos);
    final String url = loggable.getConnectionInformation().getUrl();
    final String sql = loggable.getSqlWithValues();
    final String prepared = loggable.getSql();
    final BatchInformation batchInformation = BATCH_INFORMATION.get();

    final StringBuilder msgBuilder =
        new StringBuilder()
            .append(System.lineSeparator())
            .append(System.lineSeparator())
            .append(formatSql(sql))
            .append(System.lineSeparator())
            .append("-------------------------------------------------------------")
            .append(System.lineSeparator())
            .append("elapsed: ")
            .append(elapsed)
            .append(" ms")
            .append(" | connection: ")
            .append(connectionId)
            .append(" | category: ")
            .append(category);

    if (batchInformation != null) {
      msgBuilder
          .append(System.lineSeparator())
          .append("batch size: ")
          .append(batchInformation.size)
          .append(" | rows affected: ")
          .append(batchInformation.rowsAffected)
          .append(" | known entries: ")
          .append(batchInformation.knownEntries);
    }
    //            + " | prepared: " + P6Util.singleLine(prepared);
    //            + " | values: " + P6Util.singleLine(prepared)

    final String msg = msgBuilder.toString();
    if (Category.ERROR.equals(category)) {
      LOG.error(msg);
    } else if (Category.WARN.equals(category)) {
      LOG.warn(msg);
    } else if (Category.DEBUG.equals(category)) {
      LOG.debug(msg);
    } else {
      LOG.info(msg);
    }
  }

  private static @Nonnull String formatSql(@Nonnull String sql) {
    final Pattern primaryPattern =
        Pattern.compile(
            "(?i)\\b(INSERT|VALUES|DELETE|UPDATE|SELECT|FROM|WHERE|JOIN|LEFT JOIN|RIGHT JOIN|INNER JOIN|ORDER BY|GROUP BY)\\b");
    final Matcher primary = primaryPattern.matcher(sql);
    final String formattedSql =
        primary.replaceAll(
            matchResult -> System.lineSeparator() + matchResult.group().toUpperCase());

    final Pattern secondaryPattern = Pattern.compile("(?i)\\b(VALUES|INTO|ON|IN|AND)\\b");
    final Matcher secondary = secondaryPattern.matcher(formattedSql);
    return secondary.replaceAll(matchResult -> matchResult.group().toUpperCase());
  }

  // from LoggingEventListener
  protected void logElapsed(
      @Nonnull Loggable loggable,
      long timeElapsedNanos,
      @Nonnull Category category,
      @Nonnull SQLException e) {
    logElapsed(
        loggable.getConnectionInformation().getConnectionId(),
        timeElapsedNanos,
        category,
        loggable);
  }

  @Override
  public void onAfterAnyExecute(
      StatementInformation statementInformation, long timeElapsedNanos, SQLException e) {

    if (LOG_STATEMENTS.get()) {
      logElapsed(statementInformation, timeElapsedNanos, Category.STATEMENT, e);
    }

    // capture the statement counts here
    final String sql = statementInformation.getSql();
    if (sql != null) {
      final String s = sql.trim().toLowerCase();
      if (s.startsWith("select")) {
        SELECTS.set(SELECTS.get() + 1);
      } else if (s.startsWith("insert")) {
        INSERTS.set(INSERTS.get() + 1);
      } else if (s.startsWith("update")) {
        UPDATES.set(UPDATES.get() + 1);
      } else if (s.startsWith("delete")) {
        DELETES.set(DELETES.get() + 1);
      } else {
        OTHER.set(OTHER.get() + 1);
      }
    }
  }

  @Override
  public void onAfterExecuteBatch(
      StatementInformation statementInformation,
      long timeElapsedNanos,
      int[] updateCounts,
      SQLException e) {
    // set batch information
    if (updateCounts != null) {
      int rowsAffected = 0;
      int knownEntries = 0; // sum of known update counts
      for (int count : updateCounts) {
        if (count == Statement.SUCCESS_NO_INFO || count == Statement.EXECUTE_FAILED) {
          continue;
        }
        rowsAffected += count;
        knownEntries++;
      }
      BATCH_INFORMATION.set(new BatchInformation(updateCounts.length, rowsAffected, knownEntries));
    }
    onAfterAnyExecute(statementInformation, timeElapsedNanos, e);
    BATCH_INFORMATION.set(null);
  }

  private record BatchInformation(int size, int rowsAffected, int knownEntries) {}
}
