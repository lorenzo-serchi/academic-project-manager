/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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
public class ResourcePath {

  public static final int MAX_TEXT_LENGTH = 50;
  public static final ResourcePath ROOT_PATH = new ResourcePath("/");

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "path", length = MAX_TEXT_LENGTH)
  private @NotBlank String pathText;

  protected ResourcePath() {}

  private ResourcePath(@Nonnull String pathText) {
    this.pathText = Objects.requireNonNull(pathText);
  }

  public static @Nonnull ResourcePath from(@Nonnull Resource parentFolder, boolean folder) {
    final StringBuilder pathBuilder =
        new StringBuilder()
            .append(parentFolder.getPathNonNull().pathText)
            .append(parentFolder.getName().getText());
    if (folder) {
      pathBuilder.append("/");
    }
    return new ResourcePath(pathBuilder.toString());
  }

  public @Nonnull String getText() {
    return pathText;
  }
}
