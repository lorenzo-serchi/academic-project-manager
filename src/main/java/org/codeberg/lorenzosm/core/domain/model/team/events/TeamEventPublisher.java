/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import org.codeberg.lorenzosm.common.domain.model.events.DomainEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public interface TeamEventPublisher extends DomainEventPublisher<TeamId, TeamEvent> {}
