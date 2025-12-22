/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.util.Set;

public interface TaskEventPublisher {

  void publish(@Nonnull TaskEvent event);

  void publish(@Nonnull Set<TaskEvent> events);

}
