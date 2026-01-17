/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public record AddAdvisorToAssignmentCommand(

    @Nonnull AssignmentId assignmentId,
    @Nonnull UserId advisorUserId) {

  public AddAdvisorToAssignmentCommand {
    Objects.requireNonNull(assignmentId);
    Objects.requireNonNull(advisorUserId);
  }
}
