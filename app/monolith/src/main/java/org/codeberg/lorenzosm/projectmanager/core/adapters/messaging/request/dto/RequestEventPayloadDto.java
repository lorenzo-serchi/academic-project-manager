/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.request.dto;

import jakarta.annotation.Nonnull;

public interface RequestEventPayloadDto {

  @Nonnull
  String requesterUserId();
}
