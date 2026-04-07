/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.assignment;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AddAdvisorToAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.GetAssignmentQuery;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.UpdateAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;

public interface AssignmentService extends ApplicationService<Assignment> {

  @Nonnull
  AssignmentDto getAssignment(@Nonnull GetAssignmentQuery query);

  @Nonnull
  CursoredPageDto<AssignmentSummaryDto> listAssignments(
      @Nonnull Query<Assignment, AssignmentCursor> query);

  @Nonnull
  Set<SpaceMemberDto> addAdvisorToAssignment(@Nonnull AddAdvisorToAssignmentCommand command);

  @Nonnull AssignmentDto updateAssignment(@Nonnull UpdateAssignmentCommand command);

  void setPendingReview(@Nonnull AssignmentId assignmentId, @Nonnull RequestId requestId);

  void removePendingReview(@Nonnull AssignmentId assignmentId);
}
