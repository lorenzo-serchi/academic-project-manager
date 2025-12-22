/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.out;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "RequestStatus", description = "Represents the status of a request.")
public enum RequestStatusDto implements ApplicationDto {
  PENDING,
  ACCEPTED,
  DENIED
}
