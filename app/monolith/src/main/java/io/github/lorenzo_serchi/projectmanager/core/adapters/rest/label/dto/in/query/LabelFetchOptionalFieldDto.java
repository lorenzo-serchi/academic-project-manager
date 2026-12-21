/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "LabelFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single label is returned. Values (case-insensitive):
        • space_id - Identifier of the space of the label.
        • parent_id - Identifier of the parent label, if any.
        • ancestors - Ancestor labels of the label.
        • children - The first page of children labels.
        • ancestor_children - The first page of children labels of each ancestor.
        • capabilities - Capabilities the user has on the label.""")
public enum LabelFetchOptionalFieldDto {
  SPACE_ID,
  PARENT_ID,
  ANCESTORS,
  CHILDREN,
  ANCESTOR_CHILDREN,
  CAPABILITIES
}
