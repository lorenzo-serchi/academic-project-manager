/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;

public interface TopicEventPublisher extends DomainEventPublisher<TopicIdExt, TopicEvent> {}
