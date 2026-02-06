/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.project;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class ProjectDescription {

  public static final int MAX_TEXT_LENGTH = 500;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "description", length = MAX_TEXT_LENGTH)
  private @NotBlank String descriptionText;

  protected ProjectDescription() {}

  public ProjectDescription(@Nonnull String descriptionText) {
    this.descriptionText = Objects.requireNonNull(descriptionText);
  }

  public static @Nonnull ProjectDescription of(@Nonnull String descriptionText) {
    return new ProjectDescription(descriptionText);
  }

  public @Nonnull String getText() {
    return descriptionText;
  }
}
