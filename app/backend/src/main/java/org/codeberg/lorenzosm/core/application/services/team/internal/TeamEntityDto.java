/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.team.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public record TeamEntityDto(
    @Nullable Long id,
    @Nonnull TeamId teamId,
    @Nonnull UserEntityDto leader,
    @Nonnull Integer membersCount,
    @Nonnull Boolean verified,
    @Nonnull Boolean discoverable,
    @Nonnull Instant createdAt,
    @Nonnull Instant lastActiveAt)
    implements EntityDto {}
