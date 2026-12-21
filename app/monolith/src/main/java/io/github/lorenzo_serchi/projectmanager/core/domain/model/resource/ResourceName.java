/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.TreeNodeName;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;

@Embeddable
public class ResourceName implements TreeNodeName {

  public static final int MAX_LENGTH = 255;
  public static final String ALLOWED_REGEX = DefaultTreeNodeName.ALLOWED_REGEX;
  public static final ResourceName ROOT_NAME;
  public static final ResourceName HOME_NAME;
  public static final ResourceName TRASH_NAME;
  public static final ResourceName ARCHIVE_NAME;

  static {
    Validate.that(MAX_LENGTH).isLessThan(DefaultTreeNodeName.MAX_LENGTH);
    ROOT_NAME = ResourceName.of("");
    HOME_NAME = ResourceName.of("home");
    TRASH_NAME = ResourceName.of("trash");
    ARCHIVE_NAME = ResourceName.of("archive");
  }

  private @NotNull DefaultTreeNodeName name;

  protected ResourceName() {}

  private ResourceName(@Nonnull DefaultTreeNodeName name) {
    this.name = Objects.requireNonNull(name);
    Validate.that(name.getText().length()).isLessThan(MAX_LENGTH).get();
  }

  public static @Nonnull ResourceName of(@Nonnull String nameText) {
    return new ResourceName(DefaultTreeNodeName.of(nameText));
  }

  public static @Nonnull ResourceName of(@Nonnull DefaultTreeNodeName name) {
    return new ResourceName(name);
  }

  public boolean isBlank() {
    return name.getText().isBlank();
  }

  @Override
  public @Nonnull String getText() {
    return name.getText();
  }

  public @Nonnull DefaultTreeNodeName asDefaultTreeNodeName() {
    return name;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(name);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceName that)) return false;
    return Objects.equals(name, that.name);
  }

  @Override
  public String toString() {
    return name.toString();
  }
}
