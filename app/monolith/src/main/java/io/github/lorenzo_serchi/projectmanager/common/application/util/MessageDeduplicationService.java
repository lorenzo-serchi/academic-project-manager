/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util;

import jakarta.annotation.Nonnull;

/** Ensures messages are processed at most once for a given subscriber. */
public interface MessageDeduplicationService {

  void markProcessed(@Nonnull String messageId, @Nonnull String subscriberId);
}
