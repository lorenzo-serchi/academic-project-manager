/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;

public final class AssignmentFactory extends DomainModelFactory {

  private AssignmentFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code advisors} are expected to be loaded with their {@code space}.
   * </ul>
   */
  public static @Nonnull Assignment initializeAssignment(
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull Instant now) {
    return Assignment.of(AssignmentIdExt.of(randomId()), task, team, advisors, now);
  }
}
