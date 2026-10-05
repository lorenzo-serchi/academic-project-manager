/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.AnnouncementEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.Announcement;

public interface AnnouncementQueryRepository
    extends QueryRepository<Announcement, AnnouncementEntityDto, AnnouncementListQuery> {}
