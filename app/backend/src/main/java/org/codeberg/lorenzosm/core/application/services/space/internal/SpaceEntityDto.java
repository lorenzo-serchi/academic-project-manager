/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.space.internal;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

public record SpaceEntityDto(
    @Nonnull Long id,
    @Nonnull SpaceId spaceId,
    @Nonnull SpaceName name,
    @Nonnull String descriptionSummary,
    @Nonnull Boolean locked,
    @Nonnull Boolean discoverable,
    @Nonnull Instant createdAt,
    @Nonnull UserEntityDto organizer,
    @Nonnull Long membersCount,
    @Nonnull Double textSearchRelevance)
    implements EntityDto {}
