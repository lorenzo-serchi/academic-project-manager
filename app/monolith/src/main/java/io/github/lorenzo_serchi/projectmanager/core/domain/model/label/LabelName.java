/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.TreeNodeName;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;

public class LabelName implements TreeNodeName {

  public static final int MAX_LENGTH = 25;
  public static final String ALLOWED_REGEX = DefaultTreeNodeName.ALLOWED_REGEX;

  private final DefaultTreeNodeName name;

  private LabelName(@Nonnull DefaultTreeNodeName name) {
    this.name = Objects.requireNonNull(name);
    Validate.that(name.getText().length()).isLessThan(MAX_LENGTH);
  }

  public static @Nonnull LabelName of(@Nonnull String nameText) {
    return new LabelName(DefaultTreeNodeName.of(nameText));
  }

  public static @Nonnull LabelName of(@Nonnull DefaultTreeNodeName name) {
    return new LabelName(name);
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
    if (!(o instanceof LabelName labelName)) return false;
    return Objects.equals(name, labelName.name);
  }
}
