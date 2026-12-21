/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "FaqListOptionalField",
    description =
        """
        Optional fields of each FAQ to request the inclusion of when a list is returned. Values (case-insensitive):
        • labels - Labels assigned to the FAQ.""")
public enum FaqListOptionalFieldDto {
  LABELS
}
