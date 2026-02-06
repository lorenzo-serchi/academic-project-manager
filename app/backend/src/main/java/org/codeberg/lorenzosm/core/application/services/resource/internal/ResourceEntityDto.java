/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.resource.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourcePath;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;

public record ResourceEntityDto(
    @Nullable Long id,
    @Nonnull ResourceId resourceId,
    @Nonnull AssignmentId assignmentId,
    @Nullable AssignmentScore assignmentScore,
    @Nonnull TaskTitle taskTitle,
    @Nonnull Boolean folder,
    @Nonnull ResourceName name,
    @Nonnull ResourcePath path,
    @Nullable String mediaType,
    @Nonnull Integer size,
    @Nonnull Set<LabelEntityDto> labels,
    @Nonnull SpaceMemberEntityDto creator,
    @Nonnull Instant createdAt)
    implements EntityDto {}
