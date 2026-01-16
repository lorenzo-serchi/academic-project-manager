/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.space.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

public record SpaceEntityDto(
    @Nullable Long id,
    @Nonnull SpaceId spaceId,
    @Nonnull SpaceName name,
    @Nonnull SpaceDescription description,
    @Nonnull Boolean locked,
    @Nonnull Boolean discoverable,
    @Nonnull Instant createdAt,
    @Nonnull UserEntityDto organizer)
    implements EntityDto {}
