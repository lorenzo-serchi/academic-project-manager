/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto;

import jakarta.annotation.Nonnull;

public interface RequestEventPayloadDto {

  @Nonnull
  String requesterUserId();
}
