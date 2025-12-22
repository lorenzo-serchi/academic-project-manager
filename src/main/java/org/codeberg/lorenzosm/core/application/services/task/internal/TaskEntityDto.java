/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task.internal;

import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;

public record TaskEntityDto(
    Long id,
    TaskId taskId,
    TaskTitle title,
    String statementSummary,
    Boolean drafted,
    Instant createdAt,
    AssignmentEntityDto assignment,
    Set<LabelEntityDto> labels
) implements EntityDto {}
