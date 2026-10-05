/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.AssignmentGenerator;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class AssignmentSeeder {

  private final AssignmentGenerator assignmentGenerator;

  @Inject
  AssignmentSeeder(@Nonnull AssignmentGenerator assignmentGenerator) {
    this.assignmentGenerator = assignmentGenerator;
  }

  public @Nonnull Set<Assignment> createAssignments(
      @Nonnull Set<Task> tasks,
      @Nonnull Set<Team> teams,
      @Nonnull Set<SpaceMember> availableAdvisors) {
    return assignmentGenerator.generateAssignments(tasks, teams, availableAdvisors);
  }
}
