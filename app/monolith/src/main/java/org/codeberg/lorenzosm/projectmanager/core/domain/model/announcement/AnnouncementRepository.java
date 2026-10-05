/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.Announcement.AnnouncementLoadableField;

public interface AnnouncementRepository
    extends Repository<Announcement, AnnouncementIdExt, AnnouncementLoadableField> {}
