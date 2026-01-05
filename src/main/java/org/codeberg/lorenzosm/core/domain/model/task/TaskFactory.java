/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.ModelFactory;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public final class TaskFactory extends ModelFactory {

  private TaskFactory() {}

  public static Task.Builder initializeTask(
      @Nonnull Space space,
      @Nonnull TaskTitle title,
      @Nonnull TaskStatement statement,
      @Nonnull SpaceMember creator) {
    return Task.newBuilder(TaskId.of(randomId()), space, title, statement, creator);
  }
}
