/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestReviewDecisionType",
    description = "The type of decision made for a request.",
    enumeration = {"accept", "deny"})
public enum RequestReviewDecisionTypeDto implements ApplicationDto {
  ACCEPT,
  DENY
}
