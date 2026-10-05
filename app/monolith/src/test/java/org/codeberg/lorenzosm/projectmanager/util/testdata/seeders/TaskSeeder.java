/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.TaskGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TaskModel;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class TaskSeeder {

  private final TaskGenerator taskGenerator;

  @Inject
  TaskSeeder(@Nonnull TaskGenerator taskGenerator) {
    this.taskGenerator = taskGenerator;
  }

  public @Nonnull Set<Task> createTasks(
      @Nonnull SpaceMember creator, @Nonnull Set<Label> availableLabels) {
    return taskGenerator.generateTasks(creator, availableLabels, TaskModel.ofDefault());
  }
}
