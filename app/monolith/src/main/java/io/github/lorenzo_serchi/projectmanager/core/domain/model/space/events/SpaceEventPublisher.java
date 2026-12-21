/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public interface SpaceEventPublisher extends DomainEventPublisher<SpaceIdExt, SpaceEvent> {}
