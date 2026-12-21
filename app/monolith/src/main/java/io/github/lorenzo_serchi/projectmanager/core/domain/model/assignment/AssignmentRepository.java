/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment.AssignmentLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public interface AssignmentRepository
    extends Repository<Assignment, AssignmentIdExt, AssignmentLoadableField> {

  /**
   * Adds the {@code advisory} and updates the topic's {@code advisorsCount}.
   *
   * @throws AssignmentException if {@code advisorsCount} would exceed {@code advisorsLimit}.
   */
  void addAdvisory(@Nonnull AssignmentAdvisory advisory, int advisorsLimit);

  /**
   * Removes the {@code AssignmentAdvisory} identified by {@code assignment} and {@code advisor},
   * and updates the assignment's {@code advisorsCount}.
   */
  void removeAdvisory(@Nonnull Assignment assignment, @Nonnull SpaceMember advisor);
}
