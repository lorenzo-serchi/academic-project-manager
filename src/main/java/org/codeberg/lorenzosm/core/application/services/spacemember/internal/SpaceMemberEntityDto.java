/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.spacemember.internal;

import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;

public record SpaceMemberEntityDto(
    Long id,
    SpaceMemberId spaceMemberId,
    SpaceId spaceId,
    SpaceRole role,
    UserEntityDto user,
    Integer maxAdvisableTasks,
    Integer activelyAdvisableTasks,
    Instant joinedAt
) implements EntityDto {}
