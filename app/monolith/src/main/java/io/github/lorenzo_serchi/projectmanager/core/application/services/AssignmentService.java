/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;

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
