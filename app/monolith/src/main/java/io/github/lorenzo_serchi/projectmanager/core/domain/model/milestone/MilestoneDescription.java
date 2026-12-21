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
public class MilestoneDescription {

  public static final int MAX_LENGTH = 255;

  @Size(max = MAX_LENGTH)
  @Column(name = "description", length = MAX_LENGTH)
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

  @Override
  public int hashCode() {
    return Objects.hashCode(descriptionText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof MilestoneDescription that)) return false;
    return Objects.equals(descriptionText, that.descriptionText);
  }

  @Override
  public String toString() {
    return descriptionText;
  }
}
