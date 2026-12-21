/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryLoadableField;

public interface InboxEntryRepository
    extends Repository<InboxEntry, InboxEntryId, InboxEntryLoadableField> {}
