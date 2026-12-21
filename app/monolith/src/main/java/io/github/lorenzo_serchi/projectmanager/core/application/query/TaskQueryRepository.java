/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TaskEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;

public interface TaskQueryRepository extends QueryRepository<Task, TaskEntityDto, TaskListQuery> {

  HeadlineOptions DEFAULT_STATEMENT_HEADLINE_OPTIONS = HeadlineOptions.ofDefault();
  int DEFAULT_STATEMENT_SUMMARY_CUTOFF = 500;
}
