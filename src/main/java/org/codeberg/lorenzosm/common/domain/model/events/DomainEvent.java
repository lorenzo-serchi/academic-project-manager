/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.events;

import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.EntityId;

public interface DomainEvent<I extends EntityId> {

  String id();

  Instant timestamp();

  I aggregateId();
}
