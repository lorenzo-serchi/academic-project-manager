/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;

public record TopicLabelAssignmentCommand(
    @Nonnull TopicIdExt topicId, @Nonnull LabelIdExt labelId) {

  public TopicLabelAssignmentCommand {
    Objects.requireNonNull(topicId);
    Objects.requireNonNull(labelId);
  }
}
