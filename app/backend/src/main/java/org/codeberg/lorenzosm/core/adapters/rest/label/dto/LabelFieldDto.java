/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "LabelField",
    description =
        """
          Available fields to request the inclusion of. Values (case-insensitive):
          \n• children_labels - The set of children labels of a given label.""")
public enum LabelFieldDto {
  CHILDREN_LABELS
}
