/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class SpaceDescription {

  public static final int MAX_TEXT_LENGTH = 2000;

  // TODO: [performance] check that this is lazy loaded
  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "description", length = MAX_TEXT_LENGTH)
  private @NotNull String descriptionText;

  protected SpaceDescription() {}

  private SpaceDescription(@Nonnull String descriptionText) {
    this.descriptionText = Objects.requireNonNull(descriptionText);
  }

  public static SpaceDescription of(@Nonnull String descriptionText) {
    return new SpaceDescription(descriptionText);
  }

  public static SpaceDescription emptyDescription() {
    return new SpaceDescription("");
  }

  public @Nonnull String getText() {
    return descriptionText;
  }
}
