/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "FaqFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single FAQ is returned. Values (case-insensitive):
        • labels - Labels assigned to the FAQ.
        • capabilities - Capabilities the user has on the FAQ.""")
public enum FaqFetchOptionalFieldDto {
  LABELS,
  CAPABILITIES
}
