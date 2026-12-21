/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class UserSummary {

  public static final int MAX_LENGTH = 250;

  @Size(max = MAX_LENGTH)
  @Column(name = "user_summary", length = MAX_LENGTH)
  private @NotNull String summaryText;

  protected UserSummary() {}

  private UserSummary(@Nonnull String summaryText) {
    this.summaryText = summaryText;
  }

  public static @Nonnull UserSummary of(@Nonnull String summaryText) {
    return new UserSummary(summaryText);
  }

  public @Nonnull String getText() {
    return summaryText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(summaryText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UserSummary that)) return false;
    return Objects.equals(summaryText, that.summaryText);
  }

  @Override
  public String toString() {
    return summaryText;
  }
}
