/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree;

import jakarta.annotation.Nonnull;

public interface TreeNodeName {
  @Nonnull
  String getText();
}
