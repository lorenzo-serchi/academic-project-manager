/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.factories;

import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityManager;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.services.AssignmentDomainService;
import org.codeberg.lorenzosm.core.domain.services.TaskDomainService;
import org.codeberg.lorenzosm.core.domain.services.TeamDomainService;

public final class DomainServiceFactory {

  private DomainServiceFactory() {}

  public static @Nonnull AssignmentDomainService assignmentDomainService(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new AssignmentDomainService(
        RepositoryFactory.teamRepository(em, repositoryConfig),
        RepositoryFactory.taskRepository(em, repositoryConfig));
  }

  public static @Nonnull TaskDomainService taskDomainService(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new TaskDomainService(
        RepositoryFactory.taskRepository(em, repositoryConfig),
        RepositoryFactory.spaceMemberRepository(em, repositoryConfig));
  }

  public static @Nonnull TeamDomainService teamDomainService(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new TeamDomainService();
  }
}
