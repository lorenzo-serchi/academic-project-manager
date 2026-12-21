/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public interface TeamMemberEventPublisher
    extends DomainEventPublisher<TeamMemberIdExt, TeamMemberEvent> {}
