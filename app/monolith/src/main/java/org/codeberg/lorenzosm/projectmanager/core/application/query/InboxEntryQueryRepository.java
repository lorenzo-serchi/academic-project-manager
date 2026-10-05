/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.InboxEntryEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry;

public interface InboxEntryQueryRepository
    extends QueryRepository<InboxEntry, InboxEntryEntityDto, InboxEntryListQuery> {}
