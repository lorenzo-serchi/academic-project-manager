/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.AssignmentEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;

public interface AssignmentQueryRepository
    extends QueryRepository<Assignment, AssignmentEntityDto, AssignmentListQuery> {
  int DEFAULT_TASK_STATEMENT_SUMMARY_CUTOFF = 500;
}
