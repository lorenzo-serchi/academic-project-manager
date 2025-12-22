/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task.internal;

import java.time.Instant;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentScore;

public record AssignmentEntityDto(
    Long id,
    TeamEntityDto assignedTeam,
    AssignmentProgress progress,
    AssignmentScore score,
    Boolean published,
    Instant lastActiveAt) {}
