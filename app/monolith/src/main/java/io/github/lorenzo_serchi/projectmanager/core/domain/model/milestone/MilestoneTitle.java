/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.milestone;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class MilestoneTitle {

  public static final int MAX_LENGTH = 50;

  @Size(max = MAX_LENGTH)
  @Column(name = "title", length = MAX_LENGTH)
  private @NotBlank String titleText;

  protected MilestoneTitle() {}

  public MilestoneTitle(@Nonnull String titleText) {
    this.titleText = Objects.requireNonNull(titleText);
  }

  public static @Nonnull MilestoneTitle of(@Nonnull String titleText) {
    return new MilestoneTitle(titleText);
  }

  public @Nonnull String getText() {
    return titleText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(titleText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof MilestoneTitle that)) return false;
    return Objects.equals(titleText, that.titleText);
  }

  @Override
  public String toString() {
    return titleText;
  }
}
