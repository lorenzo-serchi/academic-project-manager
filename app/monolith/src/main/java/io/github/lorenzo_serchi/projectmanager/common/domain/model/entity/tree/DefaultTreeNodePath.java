/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree;

import io.hypersistence.utils.hibernate.type.basic.PostgreSQLLTreeType;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.exceptions.TreeException;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;
import org.hibernate.annotations.Type;

/** see <a href="https://www.postgresql.org/docs/current/ltree.html">PostgreSQL ltree</a> */
@Embeddable
public class DefaultTreeNodePath implements TreeNodePath {

  public static final int MAX_LENGTH = 65535;
  private static final char SEPARATOR = '.';

  // FIXME should be private (see [#1] in AbstractTreeNode)
  @Max(value = MAX_LENGTH)
  @Type(PostgreSQLLTreeType.class)
  @Column(name = "path", columnDefinition = "ltree", length = MAX_LENGTH)
  protected @NotNull String pathText;

  protected DefaultTreeNodePath() {}

  private DefaultTreeNodePath(@Nonnull DefaultTreeNodePathBuilder<?, ?> builder) {
    pathText = builder.pathText;
    Validate.that(pathText.length())
        .isLessThan(MAX_LENGTH)
        .orElseThrow(() -> TreeException.ofNodePathLengthLimitReached(MAX_LENGTH));
  }

  public static @Nonnull DefaultTreeNodePath ofEmpty() {
    return new DefaultTreeNodePathBuilder<>().build();
  }

  public static @Nonnull DefaultTreeNodePath of(@Nonnull String pathText) {
    return new DefaultTreeNodePathBuilder<>(pathText).build();
  }

  public static <P extends TreeNodePath, N extends TreeNodeName>
      @Nonnull DefaultTreeNodePathBuilder<P, N> from(@Nonnull String pathText) {
    return new DefaultTreeNodePathBuilder<>(pathText);
  }

  public static <P extends TreeNodePath, N extends TreeNodeName>
      @Nonnull DefaultTreeNodePathBuilder<P, N> from(
          @Nonnull P path, @Nullable Character separator) {
    return new DefaultTreeNodePathBuilder<>(path, separator);
  }

  public static <T extends TreeNode<T>>
      @Nonnull DefaultTreeNodePathBuilder<TreeNodePath, TreeNodeName> from(
          @Nonnull T parent, @Nullable Character separator) {
    return new DefaultTreeNodePathBuilder<>(parent.getFullPath(), separator);
  }

  public boolean isPrefixOf(@Nonnull DefaultTreeNodePath other) {
    return other.pathText.startsWith(this.pathText);
  }

  public @Nonnull String getText(char externalSeparator) {
    return pathText.replace(SEPARATOR, externalSeparator);
  }

  @Override
  public @Nonnull String getText() {
    return pathText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(pathText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof DefaultTreeNodePath that)) return false;
    return Objects.equals(pathText, that.pathText);
  }

  @Override
  public String toString() {
    return pathText;
  }

  public static final class DefaultTreeNodePathBuilder<
      P extends TreeNodePath, N extends TreeNodeName> {

    private final StringBuilder pathTextBuilder;
    private String pathText;

    private DefaultTreeNodePathBuilder() {
      this.pathTextBuilder = new StringBuilder();
    }

    private DefaultTreeNodePathBuilder(@Nonnull String pathText) {
      this.pathTextBuilder = new StringBuilder(pathText);
    }

    private DefaultTreeNodePathBuilder(@Nonnull N name) {
      this.pathTextBuilder = new StringBuilder(name.getText());
    }

    private DefaultTreeNodePathBuilder(@Nonnull P path, @Nullable Character externalSeparator) {
      this.pathTextBuilder =
          new StringBuilder(
              externalSeparator != null
                  ? path.getText().replace(externalSeparator, SEPARATOR)
                  : path.getText());
    }

    public @Nonnull DefaultTreeNodePathBuilder<P, N> append(@Nonnull N name) {
      if (!pathTextBuilder.isEmpty()) {
        pathTextBuilder.append(SEPARATOR);
      }
      pathTextBuilder.append(name.getText());
      return this;
    }

    public @Nonnull DefaultTreeNodePath build() {
      pathText = pathTextBuilder.toString();
      return new DefaultTreeNodePath(this);
    }
  }
}
