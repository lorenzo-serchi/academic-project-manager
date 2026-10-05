/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessage.TopicMessageLoadableField;

public interface TopicMessageRepository
    extends Repository<TopicMessage, TopicMessageIdExt, TopicMessageLoadableField> {}
