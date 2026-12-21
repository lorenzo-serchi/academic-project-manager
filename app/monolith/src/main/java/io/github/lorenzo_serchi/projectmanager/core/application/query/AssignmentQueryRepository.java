/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AssignmentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;

public interface AssignmentQueryRepository
    extends QueryRepository<Assignment, AssignmentEntityDto, AssignmentListQuery> {
  int DEFAULT_TASK_STATEMENT_SUMMARY_CUTOFF = 500;
}
