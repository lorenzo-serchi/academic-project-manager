/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "LabelListOptionalField",
    description =
        """
        Optional fields of each label to request the inclusion of when a list is returned. Values (case-insensitive):
        • space_id - Identifier of the space of the label.
        • parent_id - Identifier of the parent label, if any.
        • ancestors - Ancestor labels of the label.
        • children - The first page of children labels.
        • ancestor_children - The first page of children labels of each ancestor.""")
public enum LabelListOptionalFieldDto {
  SPACE_ID,
  PARENT_ID,
  ANCESTORS,
  CHILDREN,
  ANCESTOR_CHILDREN,
}
