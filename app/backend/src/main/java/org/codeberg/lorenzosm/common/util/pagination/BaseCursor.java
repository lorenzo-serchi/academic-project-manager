/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.util.pagination;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Duration;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public abstract class BaseCursor<E extends AbstractBaseEntity> {

  private static final long DEFAULT_ID = 1L;
  private static final Duration DEFAULT_VALIDITY = Duration.ofMinutes(30);

  private final long id;
  private final Instant expiry;
  private final Double textSearchRelevance;
  private final String textSearchQuery;

  protected BaseCursor() {
    this(DEFAULT_ID, null, null);
  }

  protected BaseCursor(long id) {
    this.id = id;
    this.textSearchRelevance = null;
    this.textSearchQuery = null;
    this.expiry = Instant.now().plus(DEFAULT_VALIDITY);
  }

  protected BaseCursor(
      long id, @Nullable Double textSearchRelevance, @Nullable String textSearchQuery) {
    this.id = id;
    this.textSearchRelevance = textSearchRelevance;
    this.textSearchQuery = textSearchQuery;
    this.expiry = Instant.now().plus(DEFAULT_VALIDITY);
  }

  public long getId() {
    return id;
  }

  public @Nullable Double getRelevance() {
    return textSearchRelevance;
  }

  public @Nullable String getTextSearchQuery() {
    return textSearchQuery;
  }

  public @Nonnull String getTextSearchQueryOrBlank() {
    return textSearchQuery != null ? textSearchQuery : "";
  }

  public @Nonnull Instant getExpiry() {
    return expiry;
  }
}
