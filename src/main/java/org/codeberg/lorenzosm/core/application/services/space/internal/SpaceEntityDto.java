/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.space.internal;

import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

public record SpaceEntityDto(
    Long id,
    SpaceId spaceId,
    SpaceName name,
    SpaceDescription description,
    Boolean locked,
    Boolean discoverable,
    Instant createdAt,
    UserEntityDto organizer)
    implements EntityDto {}
