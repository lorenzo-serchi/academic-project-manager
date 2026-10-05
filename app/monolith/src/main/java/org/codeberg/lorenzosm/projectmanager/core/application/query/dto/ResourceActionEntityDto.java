/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public record ResourceActionEntityDto(
    // non-optional fields
    long id,
    @Nonnull ResourceActionIdExt actionId,
    @Nonnull ResourceActionType type,
    @Nonnull ResourceIdExt resourceId,
    @Nullable ResourceIdExt oldParentId,
    @Nullable ResourceName oldName,
    @Nullable ResourceIdExt newParentId,
    @Nullable ResourceName newName,
    @Nonnull UserIdExt actorUserId,
    @Nonnull Instant timestamp)
    implements EntityDto {}
