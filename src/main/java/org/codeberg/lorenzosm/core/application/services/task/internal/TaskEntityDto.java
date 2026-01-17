/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.assignment.internal.AssignmentEntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;

public record TaskEntityDto(
    @Nullable Long id,
    @Nonnull TaskId taskId,
    @Nonnull TaskTitle title,
    @Nonnull String statementSummary,
    @Nonnull Boolean drafted,
    @Nonnull Instant createdAt,
    @Nullable AssignmentEntityDto assignment,
    @Nonnull SpaceId spaceId,
    @Nonnull SpaceName spaceName,
    @Nonnull Set<LabelEntityDto> labels)
    implements EntityDto {}
