/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree;

import jakarta.annotation.Nonnull;

public interface TreeNodePath {
  @Nonnull
  String getText();
}
