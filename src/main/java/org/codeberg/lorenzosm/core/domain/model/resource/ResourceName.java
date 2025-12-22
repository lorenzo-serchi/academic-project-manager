/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class ResourceName {

  public static final int MAX_TEXT_LENGTH = 20;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "name", length = MAX_TEXT_LENGTH)
  private @NotBlank String nameText;

  protected ResourceName() {}

  public ResourceName(@Nonnull String nameText) {
    this.nameText = Objects.requireNonNull(nameText);
  }

  public static @Nonnull ResourceName of(@Nonnull String nameText) {
    return new ResourceName(nameText);
  }

  public @Nonnull String getText(){
    return nameText;
  }
}
