/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public class UserSummary {

  public static final int MAX_TEXT_LENGTH = 250;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "user_summary", length = MAX_TEXT_LENGTH)
  private @NotNull String summaryText;

  protected UserSummary() {}

  private UserSummary(@Nonnull String summaryText) {
    this.summaryText = summaryText;
  }

  public static UserSummary of(@Nonnull String summaryText) {
    return new UserSummary(summaryText);
  }

  public @Nonnull String getText() {
    return summaryText;
  }
}
