/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;

public final class FaqCursor extends BaseCursor<Faq> {

  private String question;
  private Instant createdAt;

  public FaqCursor() {}

  public FaqCursor(long id, @Nullable String question, @Nullable Instant createdAt) {
    super(id);
    this.question = question;
    this.createdAt = createdAt;
  }

  public @Nullable String getQuestion() {
    return question;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
