/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;

public interface TreeNode<T extends TreeNode<T>> {

  @Nonnull
  TreeNodeName getName();

  byte getChildrenCount();

  byte getDepth();

  @Nonnull
  TreeNodePath getPath();

  @Nonnull
  TreeNodePath getFullPath();

  @Nonnull
  DomainCapability canAddChild();
}
