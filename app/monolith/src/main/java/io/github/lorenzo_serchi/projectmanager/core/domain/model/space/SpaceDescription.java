/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space;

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

  public static final int MAX_LENGTH = 2000;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_LENGTH)
  @Column(name = "description", length = MAX_LENGTH)
  private @NotNull String descriptionText;

  protected SpaceDescription() {}

  private SpaceDescription(@Nonnull String descriptionText) {
    this.descriptionText = Objects.requireNonNull(descriptionText);
  }

  public static @Nonnull SpaceDescription of(@Nonnull String descriptionText) {
    return new SpaceDescription(descriptionText);
  }

  public static @Nonnull SpaceDescription emptyDescription() {
    return new SpaceDescription("");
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
    if (!(o instanceof SpaceDescription that)) return false;
    return Objects.equals(descriptionText, that.descriptionText);
  }

  @Override
  public String toString() {
    return descriptionText;
  }
}
