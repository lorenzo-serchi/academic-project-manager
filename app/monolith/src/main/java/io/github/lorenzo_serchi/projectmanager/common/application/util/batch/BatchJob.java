/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util.batch;

import jakarta.annotation.Nonnull;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Predicate;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.Pagination;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BatchJob {

  private static final Logger log = LoggerFactory.getLogger(BatchJob.class);
  private final Clock clock;
  private final UUID id;
  private final String name;
  private final BatchJobSettings settings;
  private int currentPage;
  private Instant startedAt;
  private Instant endedAt;
  private Exception abortCause;
  private BatchJobAbortReason abortReason;
  private Boolean success;

  private BatchJob(@Nonnull Builder builder) {
    clock = builder.clock;
    id = builder.id;
    name = builder.name;
    settings = builder.settings;
    currentPage = 0;
    startedAt = builder.startedAt;
    endedAt = null;
    abortCause = null;
    abortReason = null;
    success = null;
  }

  public static @Nonnull Builder newBuilder(@Nonnull Clock clock) {
    return new Builder(clock);
  }

  public void start(@Nonnull Predicate<Pagination> loadMore) {
    log.info("[{}] Batch-job started.", name);
    startedAt = clock.instant();
    boolean nextPageRequested = true;
    while (nextPageRequested && currentPage < settings.maxPages()) {
      final Pagination pagination = new Pagination(currentPage, settings.pageSize());
      try {
        nextPageRequested = loadMore.test(pagination);
      } catch (Exception e) {
        abortWithException(e);
        throw new UnsuccessfulBatchJobException(this);
      }
      currentPage++;
    }
    if (currentPage >= settings.maxPages()) {
      abortWithReason(BatchJobAbortReason.PAGES_LIMIT_REACHED);
    }
    end();

    log.info("[{}] Batch-job ended.", name);
    log.info("[{}] Details: {}", name, this);
  }

  private void end() {
    if (endedAt == null) {
      endedAt = clock.instant();
      success = true;
    }
  }

  private void abortWithReason(@Nonnull BatchJobAbortReason reason) {
    endedAt = clock.instant();
    success = false;
    abortReason = reason;
    if (settings.logOnAbort()) {
      log.error("batch job failed {}", this);
    }
  }

  private void abortWithException(@Nonnull Exception e) {
    abortCause = e;
    abortWithReason(BatchJobAbortReason.EXCEPTION);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", BatchJob.class.getSimpleName() + "[", "]")
        .add("id=" + id)
        .add("settings=" + settings)
        .add("currentPage=" + currentPage)
        .add("success=" + success)
        .add("startedAt=" + startedAt)
        .add("endedAt=" + endedAt)
        .add("duration=" + Duration.between(startedAt, endedAt))
        .add("abortCause=" + abortCause)
        .add("abortReason=" + abortReason)
        .toString();
  }

  public static final class Builder {

    private final Clock clock;
    private final UUID id = UUID.randomUUID();
    private final Instant startedAt;

    private final BatchJobSettings settings = BatchJobSettings.ofDefault();
    private String name = id.toString();

    private Builder(@Nonnull Clock clock) {
      this.clock = clock;
      this.startedAt = clock.instant();
    }

    public Builder withName(@Nonnull String name) {
      this.name = name + "-" + id.toString().substring(0, 8);
      return this;
    }

    public BatchJob build() {
      return new BatchJob(this);
    }

    public void start(@Nonnull Predicate<Pagination> loadMore) {
      final BatchJob batchJob = new BatchJob(this);
      batchJob.start(loadMore);
    }
  }
}
