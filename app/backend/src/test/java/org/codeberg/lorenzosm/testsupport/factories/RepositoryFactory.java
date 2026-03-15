/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.factories;

import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityManager;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.PostgresJpaUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.announcement.JpaAnnouncementRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.announcement.JpaAnnouncementSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.announcement.JpaAnnouncementSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.assignment.AssignmentProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.faq.JpaFaqRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.faq.JpaFaqSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.faq.JpaFaqSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.faq.JpaFaqUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.label.JpaLabelRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.label.JpaLabelSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.label.JpaLabelSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.label.JpaLabelUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.label.LabelProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.spacemember.JpaSpaceMemberRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.spacemember.JpaSpaceMemberSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.spacemember.SpaceMemberProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.task.TaskProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.team.TeamProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserRepository;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserSortRuleMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.user.UserProjector;
import org.codeberg.lorenzosm.core.application.services.task.internal.TaskQueryRepository;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementRepository;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqRepository;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;

public final class RepositoryFactory {

  private static final JpaUtils jpaUtils = new PostgresJpaUtils();

  private RepositoryFactory() {}

  public static @Nonnull UserRepository userRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return jpaUserRepository(em, repositoryConfig);
  }

  public static @Nonnull JpaUserRepository jpaUserRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaUserRepository(
        new JpaUserSpecificationMapper(jpaUtils),
        new JpaUserSortRuleMapper(),
        new UserProjector(),
        em,
        repositoryConfig);
  }

  public static @Nonnull UserQueryRepository userQueryRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return jpaUserRepository(em, repositoryConfig);
  }

  public static @Nonnull AnnouncementRepository announcementRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaAnnouncementRepository(
        new JpaAnnouncementSpecificationMapper(
            new JpaSpaceUtils(new JpaSpaceSpecificationMapper(jpaUtils)), jpaUtils),
        new JpaAnnouncementSortRuleMapper(),
        em,
        repositoryConfig);
  }

  public static @Nonnull FaqRepository faqRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaFaqRepository(
        new JpaFaqSpecificationMapper(new JpaSpaceUtils(new JpaSpaceSpecificationMapper(jpaUtils))),
        new JpaFaqSortRuleMapper(),
        em,
        repositoryConfig,
        new JpaFaqUtils(new LabelProjector()),
        jpaUtils);
  }

  public static @Nonnull LabelRepository labelRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaLabelRepository(
        new JpaLabelSpecificationMapper(
            new JpaSpaceUtils(new JpaSpaceSpecificationMapper(jpaUtils)), jpaUtils),
        new JpaLabelSortRuleMapper(),
        em,
        repositoryConfig,
        new LabelProjector(),
        new JpaLabelUtils(new LabelProjector()));
  }

  public static @Nonnull SpaceRepository spaceRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return jpaSpaceRepository(em, repositoryConfig);
  }

  public static @Nonnull JpaSpaceRepository jpaSpaceRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaSpaceRepository(
        new JpaSpaceSpecificationMapper(jpaUtils),
        new JpaSpaceSortRuleMapper(jpaUtils),
        new UserProjector(),
        em,
        repositoryConfig,
        jpaUtils);
  }

  public static @Nonnull SpaceMemberRepository spaceMemberRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaSpaceMemberRepository(
        new JpaSpaceMemberSpecificationMapper(
            new JpaSpaceUtils(new JpaSpaceSpecificationMapper(jpaUtils)),
            new JpaUserUtils(new JpaUserSpecificationMapper(jpaUtils), new UserProjector())),
        new JpaSpaceMemberSortRuleMapper(),
        new SpaceMemberProjector(new UserProjector()),
        em,
        repositoryConfig);
  }

  public static @Nonnull TaskRepository taskRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return jpaTaskRepository(em, repositoryConfig);
  }

  public static @Nonnull TaskQueryRepository taskQueryRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return jpaTaskRepository(em, repositoryConfig);
  }

  public static @Nonnull JpaTaskRepository jpaTaskRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaTaskRepository(
        new JpaTaskSpecificationMapper(
            new JpaSpaceUtils(new JpaSpaceSpecificationMapper(jpaUtils)), jpaUtils),
        new JpaTaskSortRuleMapper(jpaUtils),
        new TaskProjector(jpaUtils),
        new JpaTaskUtils(
            new AssignmentProjector(new TeamProjector()),
            new LabelProjector(),
            new JpaUserUtils(new JpaUserSpecificationMapper(jpaUtils), new UserProjector()),
            new JpaTaskSpecificationMapper(
                new JpaSpaceUtils(new JpaSpaceSpecificationMapper(jpaUtils)), jpaUtils)),
        em,
        repositoryConfig);
  }

  public static @Nonnull TeamRepository teamRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new JpaTeamRepository(
        new JpaTeamSpecificationMapper(
            new JpaUserSpecificationMapper(jpaUtils),
            new JpaSpaceUtils(new JpaSpaceSpecificationMapper(jpaUtils))),
        new JpaTeamSortRuleMapper(),
        new TeamProjector(),
        em,
        repositoryConfig,
        new JpaUserUtils(new JpaUserSpecificationMapper(jpaUtils), new UserProjector()));
  }
}
