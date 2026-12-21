/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com> 
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Objects;

/** see <a href="https://www.postgresql.org/docs/current/ltree.html">PostgreSQL ltree</a> */
@Embeddable
public class DefaultTreeNodeName implements TreeNodeName {

  public static final int MAX_LENGTH = 1000;
  public static final String ALLOWED_REGEX = "[A-Za-z0-9_-]*";

  // FIXME should be private (see [#1] in AbstractTreeNode)
  @Size(max = MAX_LENGTH)
  @Pattern(regexp = ALLOWED_REGEX)
  @Column(name = "name", length = MAX_LENGTH)
  protected @NotNull String nameText;

  protected DefaultTreeNodeName() {}

  private DefaultTreeNodeName(@Nonnull String nameText) {
    this.nameText = nameText;
  }

  public static @Nonnull DefaultTreeNodeName of(@Nonnull String nameText) {
    return new DefaultTreeNodeName(nameText);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(nameText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof DefaultTreeNodeName nodeName)) return false;
    return Objects.equals(nameText, nodeName.nameText);
  }

  @Override
  public String toString() {
    return nameText;
  }

  @Override
  public @Nonnull String getText() {
    return nameText;
  }
}
