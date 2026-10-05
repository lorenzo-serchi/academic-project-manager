/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;

public record AssignmentFetchQuery(
    @Nonnull AssignmentIdExt assignmentId, @Nonnull AssignmentFetchOptions fetchOptions) {

  public AssignmentFetchQuery {
    Objects.requireNonNull(assignmentId);
    Objects.requireNonNull(fetchOptions);
  }

  public static @Nonnull AssignmentFetchQuery ofDefault(@Nonnull AssignmentIdExt assignmentId) {
    return new AssignmentFetchQuery(assignmentId, AssignmentFetchOptions.ofDefault());
  }
}
