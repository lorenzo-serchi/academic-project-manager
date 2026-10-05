/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;

public record ResourceLabelAssignmentCommand(
    @Nonnull ResourceIdExt resourceId, @Nonnull LabelIdExt labelId) {

  public ResourceLabelAssignmentCommand {
    Objects.requireNonNull(resourceId);
    Objects.requireNonNull(labelId);
  }
}
