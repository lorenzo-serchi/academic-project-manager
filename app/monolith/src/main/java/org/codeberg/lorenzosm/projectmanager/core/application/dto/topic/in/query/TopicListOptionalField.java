/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;

public enum TopicListOptionalField implements ListOptionalField {
  CREATOR,
  LABELS,
  ROOT_MESSAGES,
}
