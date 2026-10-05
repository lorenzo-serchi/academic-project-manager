/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryLoadableField;

public interface InboxEntryRepository
    extends Repository<InboxEntry, InboxEntryId, InboxEntryLoadableField> {}
