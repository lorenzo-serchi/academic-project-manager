/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.spacemember.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;

public record SpaceMemberEntityDto(
    @Nullable Long id,
    @Nonnull SpaceMemberId spaceMemberId,
    @Nonnull SpaceId spaceId,
    @Nonnull SpaceRole role,
    @Nonnull UserEntityDto user,
    @Nullable Integer maxAdvisableTasks,
    @Nullable Integer activelyAdvisableTasks,
    @Nonnull Instant joinedAt)
    implements EntityDto {}
