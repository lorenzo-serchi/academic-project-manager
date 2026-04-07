/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.assignment.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;

public record AssignmentEntityDto(
    @Nonnull Long id,
    @Nonnull AssignmentId assignmentId,
    @Nonnull TaskTitle taskTitle,
    @Nonnull TeamEntityDto assignedTeam,
    @Nonnull AssignmentProgress progress,
    @Nullable AssignmentScore score,
    @Nonnull Boolean published,
    @Nonnull Instant lastActiveAt,
    @Nullable Set<LabelEntityDto> labels)
    implements EntityDto {}
