/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.team.internal;

import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public record TeamEntityDto(
    Long id,
    TeamId teamId,
    UserEntityDto leader,
    Integer membersCount,
    Boolean verified,
    Boolean discoverable,
    Instant createdAt
) implements EntityDto {}
