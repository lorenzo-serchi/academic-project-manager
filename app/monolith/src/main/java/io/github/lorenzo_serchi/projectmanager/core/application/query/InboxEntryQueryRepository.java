/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.InboxEntryEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;

public interface InboxEntryQueryRepository
    extends QueryRepository<InboxEntry, InboxEntryEntityDto, InboxEntryListQuery> {}
