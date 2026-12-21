/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;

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
