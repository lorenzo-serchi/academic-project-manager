/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestStatus",
    description = "Status of a request.",
    enumeration = {"pending", "accepted", "denied", "cancelled"})
public enum RequestStatusDto implements ApplicationDto {
  PENDING,
  ACCEPTED,
  DENIED,
  CANCELLED;
}
