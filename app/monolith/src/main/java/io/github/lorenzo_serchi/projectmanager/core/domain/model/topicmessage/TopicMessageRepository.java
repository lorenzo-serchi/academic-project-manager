/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage.TopicMessageLoadableField;

public interface TopicMessageRepository
    extends Repository<TopicMessage, TopicMessageIdExt, TopicMessageLoadableField> {}
