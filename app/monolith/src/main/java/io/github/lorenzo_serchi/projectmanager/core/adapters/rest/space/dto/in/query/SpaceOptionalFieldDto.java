/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicOptionalField",
    description =
        """
        Available optional fields to request the inclusion of. Values (case-insensitive):
        • capabilities - Capabilities the user has on the space.""")
public enum SpaceOptionalFieldDto {
  CAPABILITIES
}
