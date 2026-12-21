/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single resource is included. Values (case-insensitive):
        • creator - The creator of the resource.
        • assignment_id - The identifier of the assignment that the resource belongs to.
        • assignment_score - The score given to the assignment that the resource belongs to.
        • task_title - The title of the task that the resource belongs to.
        • labels - The labels applied to the resource.
        • children - The first page of children resources.
        • parent_id - The identifier of the parent folder.
        • ancestors - Ancestor folders of the resource.
        • ancestor_children - The first page of children resources of each ancestor.
        • capabilities - Capabilities the user has on the resource.""")
public enum ResourceFetchOptionalFieldDto {
  CREATOR,
  ASSIGNMENT_ID,
  ASSIGNMENT_SCORE,
  TASK_TITLE,
  LABELS,
  CHILDREN,
  PARENT_ID,
  ANCESTORS,
  ANCESTOR_CHILDREN,
  CAPABILITIES
}
