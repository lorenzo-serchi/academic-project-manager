/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.milestone;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class MilestoneTitle {

  public static final int MAX_TEXT_LENGTH = 50;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "title", length = MAX_TEXT_LENGTH)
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
}
