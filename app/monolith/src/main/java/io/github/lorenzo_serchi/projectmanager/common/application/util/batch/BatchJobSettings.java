/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util.batch;

import java.util.StringJoiner;

public class BatchJobSettings {

  private static final int DEFAULT_PAGE_SIZE = 100;
  private static final int DEFAULT_MAX_PAGES = 10;

  private final int pageSize;
  private final int maxPages;
  private final boolean logOnAbort;

  private BatchJobSettings(Builder builder) {
    pageSize = builder.pageSize;
    maxPages = builder.maxPages;
    logOnAbort = builder.logOnAbort;
  }

  public static BatchJobSettings ofDefault() {
    return new Builder().build();
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public int pageSize() {
    return pageSize;
  }

  public int maxPages() {
    return maxPages;
  }

  public boolean logOnAbort() {
    return logOnAbort;
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", BatchJobSettings.class.getSimpleName() + "[", "]")
        .add("pageSize=" + pageSize)
        .add("maxPages=" + maxPages)
        .add("logOnAbort=" + logOnAbort)
        .toString();
  }

  public static final class Builder {

    private int pageSize = DEFAULT_PAGE_SIZE;
    private int maxPages = DEFAULT_MAX_PAGES;
    private boolean logOnAbort = true;

    private Builder() {}

    public Builder pageSize(int pageSize) {
      this.pageSize = pageSize;
      return this;
    }

    public Builder maxPages(int maxPages) {
      this.maxPages = maxPages;
      return this;
    }

    public Builder logOnAbort(boolean logOnAbort) {
      this.logOnAbort = logOnAbort;
      return this;
    }

    public BatchJobSettings build() {
      return new BatchJobSettings(this);
    }
  }
}
