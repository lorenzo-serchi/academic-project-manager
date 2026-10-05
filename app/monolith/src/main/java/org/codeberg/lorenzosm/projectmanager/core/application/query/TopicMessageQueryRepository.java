/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessage;

public interface TopicMessageQueryRepository
    extends QueryRepository<TopicMessage, TopicMessageEntityDto, TopicMessageListQuery> {}
