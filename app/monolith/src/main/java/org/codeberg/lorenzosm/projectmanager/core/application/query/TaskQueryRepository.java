/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.HeadlineOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TaskEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;

public interface TaskQueryRepository extends QueryRepository<Task, TaskEntityDto, TaskListQuery> {

  HeadlineOptions DEFAULT_STATEMENT_HEADLINE_OPTIONS = HeadlineOptions.ofDefault();
  int DEFAULT_STATEMENT_SUMMARY_CUTOFF = 500;
}
