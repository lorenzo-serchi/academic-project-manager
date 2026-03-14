/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.announcement.internal;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public record AnnouncementEntityDto(
    @Nonnull Long id,
    @Nonnull AnnouncementId announcementId,
    @Nonnull SpaceId spaceId,
    @Nonnull AnnouncementTitle title,
    @Nonnull AnnouncementMessage message,
    @Nonnull Instant createdAt,
    @Nonnull Instant modifiedAt)
    implements EntityDto {}
