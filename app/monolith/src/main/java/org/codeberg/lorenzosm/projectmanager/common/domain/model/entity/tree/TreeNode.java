/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;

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
