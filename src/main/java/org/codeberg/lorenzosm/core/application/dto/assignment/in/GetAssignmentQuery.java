/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;

public record GetAssignmentQuery(@Nonnull AssignmentId assignmentId) {

  public GetAssignmentQuery {
    Objects.requireNonNull(assignmentId);
  }
}
