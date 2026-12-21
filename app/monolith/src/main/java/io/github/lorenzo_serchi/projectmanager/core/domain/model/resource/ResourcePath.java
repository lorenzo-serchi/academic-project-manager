/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath.DefaultTreeNodePathBuilder;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.TreeNodePath;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;

public class ResourcePath implements TreeNodePath {

  public static final ResourcePath ROOT_PATH;
  public static final ResourcePath HOME_PATH;
  static final char SEPARATOR = '/';
  static final String SEPARATOR_REGEX = "/";
  private static final int MAX_LENGTH = (1 + ResourceName.MAX_LENGTH) * Resource.MAX_DEPTH;
  private static final int MAX_SEGMENTS = Resource.MAX_DEPTH;

  static {
    Validate.that(MAX_LENGTH).isLessThan(DefaultTreeNodePath.MAX_LENGTH);
    ROOT_PATH = ResourcePath.from(ResourceName.ROOT_NAME).build();
    HOME_PATH = ResourcePath.from(ROOT_PATH).append(ResourceName.HOME_NAME).build();
  }

  private final DefaultTreeNodePath treeNodePath;

  private final String pathText;

  private ResourcePath(@Nonnull Builder builder) {
    this.treeNodePath = builder.treeNodePath;
    this.pathText = treeNodePath.getText(SEPARATOR);
    Validate.that(pathText.length()).isLessThan(MAX_LENGTH);
    Validate.that(pathText.split(SEPARATOR_REGEX).length).isLessThan(MAX_SEGMENTS);
  }

  public static @Nonnull ResourcePath of(@Nonnull TreeNodePath path) {
    return new Builder(path.getText()).build();
  }

  public static @Nonnull ResourcePath of(@Nonnull String pathText) {
    return new Builder(pathText).build();
  }

  public static @Nonnull Builder from(@Nonnull ResourceName name) {
    return new Builder(name);
  }

  public static @Nonnull Builder from(@Nonnull ResourcePath name) {
    return new Builder(name);
  }

  public static @Nonnull Builder from(@Nonnull Resource parentFolder) {
    return new Builder(parentFolder.getPath()).append(parentFolder.getName());
  }

  @Override
  public @Nonnull String getText() {
    return pathText;
  }

  public @Nonnull DefaultTreeNodePath asTreeNodePath() {
    return treeNodePath;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(treeNodePath);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourcePath that)) return false;
    return Objects.equals(treeNodePath, that.treeNodePath);
  }

  public static final class Builder {

    private final DefaultTreeNodePathBuilder<ResourcePath, ResourceName> defaultTreeNodePathBuilder;
    private DefaultTreeNodePath treeNodePath;

    private Builder(@Nonnull String pathText) {
      defaultTreeNodePathBuilder = DefaultTreeNodePath.from(pathText);
    }

    private Builder(@Nonnull ResourceName name) {
      defaultTreeNodePathBuilder = DefaultTreeNodePath.from(name.getText());
    }

    private Builder(@Nonnull ResourcePath path) {
      defaultTreeNodePathBuilder = DefaultTreeNodePath.from(path.getText());
    }

    public Builder append(@Nonnull ResourceName name) {
      defaultTreeNodePathBuilder.append(name);
      return this;
    }

    public @Nonnull ResourcePath build() {
      treeNodePath = defaultTreeNodePathBuilder.build();
      return new ResourcePath(this);
    }
  }
}
