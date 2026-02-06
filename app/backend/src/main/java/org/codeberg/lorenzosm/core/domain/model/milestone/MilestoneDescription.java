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
public class MilestoneDescription {

  public static final int MAX_TEXT_LENGTH = 255;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "description", length = MAX_TEXT_LENGTH)
  private @NotBlank String descriptionText;

  protected MilestoneDescription() {}

  public MilestoneDescription(@Nonnull String descriptionText) {
    this.descriptionText = Objects.requireNonNull(descriptionText);
  }

  public static @Nonnull MilestoneDescription of(@Nonnull String descriptionText) {
    return new MilestoneDescription(descriptionText);
  }

  public @Nonnull String getText() {
    return descriptionText;
  }
}
