/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AnnouncementEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;

public interface AnnouncementQueryRepository
    extends QueryRepository<Announcement, AnnouncementEntityDto, AnnouncementListQuery> {}
