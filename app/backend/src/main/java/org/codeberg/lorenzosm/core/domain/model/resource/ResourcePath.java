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
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceException;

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

  public static @Nonnull ResourcePath of(@Nonnull String pathString, boolean folder) {
    final Path path;
    try {
      path = Path.of(pathString);
    } catch (InvalidPathException e) {
      throw ResourceException.ofInvalidResourcePath();
    }
    final StringBuilder pathBuilder = new StringBuilder().append(path);
    if (folder && !path.endsWith("/")) {
      pathBuilder.append("/");
    }
    return new ResourcePath(pathBuilder.toString());
  }

  public static @Nonnull ResourcePath from(@Nonnull Resource parentFolder) {
    return new ResourcePath(
        parentFolder.getPathNonNull().pathText + parentFolder.getName().getText() + '/');
  }

  public @Nonnull String getText() {
    return pathText;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourcePath that)) return false;
    return Objects.equals(pathText, that.pathText);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(pathText);
  }
}
