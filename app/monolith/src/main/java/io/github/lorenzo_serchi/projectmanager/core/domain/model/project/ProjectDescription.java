/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.project;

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

  public static final int MAX_LENGTH = 500;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_LENGTH)
  @Column(name = "description", length = MAX_LENGTH)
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

  @Override
  public int hashCode() {
    return Objects.hashCode(descriptionText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ProjectDescription that)) return false;
    return Objects.equals(descriptionText, that.descriptionText);
  }

  @Override
  public String toString() {
    return descriptionText;
  }
}
