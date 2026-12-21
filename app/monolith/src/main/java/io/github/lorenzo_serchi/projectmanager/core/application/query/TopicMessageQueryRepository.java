/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;

public interface TopicMessageQueryRepository
    extends QueryRepository<TopicMessage, TopicMessageEntityDto, TopicMessageListQuery> {}
