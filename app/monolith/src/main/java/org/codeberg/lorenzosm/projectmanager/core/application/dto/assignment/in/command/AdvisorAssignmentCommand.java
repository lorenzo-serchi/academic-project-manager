/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

public record AdvisorAssignmentCommand(
    @Nonnull AssignmentIdExt assignmentId, @Nonnull SpaceMemberIdExt advisorId) {

  public AdvisorAssignmentCommand {
    Objects.requireNonNull(assignmentId);
    Objects.requireNonNull(advisorId);
  }
}
