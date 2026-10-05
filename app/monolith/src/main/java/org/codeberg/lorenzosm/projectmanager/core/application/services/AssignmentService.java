/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;

public interface AssignmentService extends ApplicationService<Assignment> {

  @Nonnull
  AssignmentDto updateAssignment(
      @Nonnull AssignmentUpdateCommand updateCmd, @Nonnull AssignmentFetchOptions fetchOptions);

  void addAdvisorToAssignment(@Nonnull AdvisorAssignmentCommand advisorAssignmentCmd);

  void removeAdvisorFromAssignment(@Nonnull AdvisorAssignmentCommand advisorRemovalCmd);

  void setPendingReview(@Nonnull AssignmentIdExt assignmentId, @Nonnull RequestIdExt requestId);

  void removePendingReview(@Nonnull AssignmentIdExt assignmentId);

  void tombstoneAssignment(@Nonnull AssignmentIdExt assignmentId);

  @Nonnull
  AssignmentDto getAssignment(@Nonnull AssignmentFetchQuery query);

  @Nonnull
  CursoredPageDto<AssignmentDto> listAssignments(@Nonnull AssignmentListQuery query);
}
