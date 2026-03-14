/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.assignment;

import java.time.Instant;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamRepository.TeamEntityDtoPartial;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;

/**
 * A partial assignment projection with basic fields and a partial team projection.
 *
 * @see TeamEntityDtoPartial
 */
public record AssignmentEntityDtoPartial(
    Long id,
    AssignmentId assignmentId,
    TeamEntityDtoPartial assignedTeam,
    AssignmentProgress progress,
    AssignmentScore score,
    Boolean published,
    Instant lastActiveAt,
    Instant createdAt) {}
