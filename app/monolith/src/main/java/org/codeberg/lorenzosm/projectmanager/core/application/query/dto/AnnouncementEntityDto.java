/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;

public record AnnouncementEntityDto(
    // non-optional fields
    long id,
    @Nonnull AnnouncementIdExt announcementId,
    @Nonnull SpaceIdExt spaceId,
    @Nonnull AnnouncementTitle title,
    @Nonnull AnnouncementMessage message,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt)
    implements EntityDto {}
