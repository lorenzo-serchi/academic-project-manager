/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import org.codeberg.lorenzosm.common.domain.model.events.DomainEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public interface TaskEventPublisher extends DomainEventPublisher<TaskId, TaskEvent> {}
