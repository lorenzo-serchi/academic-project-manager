/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class SpaceName {

  public static final int MAX_LENGTH = 150;

  @Size(max = MAX_LENGTH)
  @Column(name = "name", length = MAX_LENGTH)
  private @NotBlank String nameText;

  protected SpaceName() {}

  private SpaceName(@Nonnull String nameText) {
    this.nameText = Objects.requireNonNull(nameText);
  }

  public static SpaceName of(@Nonnull String nameText) {
    return new SpaceName(nameText);
  }

  public @Nonnull String getText() {
    return nameText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(nameText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceName spaceName)) return false;
    return Objects.equals(nameText, spaceName.nameText);
  }

  @Override
  public String toString() {
    return nameText;
  }
}
