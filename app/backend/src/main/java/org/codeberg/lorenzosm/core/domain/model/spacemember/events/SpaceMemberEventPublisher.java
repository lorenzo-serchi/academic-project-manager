/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember.events;

import org.codeberg.lorenzosm.common.domain.model.events.DomainEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;

public interface SpaceMemberEventPublisher
    extends DomainEventPublisher<SpaceMemberId, SpaceMemberEvent> {}
