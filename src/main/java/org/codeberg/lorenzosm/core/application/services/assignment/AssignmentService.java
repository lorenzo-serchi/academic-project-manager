/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.assignment;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.core.application.dto.task.in.AssignTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentDto;

public interface AssignmentService {

  @Nonnull
  AssignmentDto assignTask(@Nonnull AssignTaskCommand assignCommand);
}
