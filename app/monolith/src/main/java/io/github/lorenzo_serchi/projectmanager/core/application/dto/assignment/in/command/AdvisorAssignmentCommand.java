/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

public record AdvisorAssignmentCommand(
    @Nonnull AssignmentIdExt assignmentId, @Nonnull SpaceMemberIdExt advisorId) {

  public AdvisorAssignmentCommand {
    Objects.requireNonNull(assignmentId);
    Objects.requireNonNull(advisorId);
  }
}
