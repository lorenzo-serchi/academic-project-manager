/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;

public interface DomainError extends Serializable {

  @Nonnull
  String errorId();
}
