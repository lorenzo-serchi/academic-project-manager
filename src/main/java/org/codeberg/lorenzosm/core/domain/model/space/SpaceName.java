/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class SpaceName {

  public static final int MAX_TEXT_LENGTH = 50;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "name", length = MAX_TEXT_LENGTH)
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
}
