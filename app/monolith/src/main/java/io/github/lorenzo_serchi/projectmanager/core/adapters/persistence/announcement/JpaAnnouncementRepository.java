/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.AnnouncementQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AnnouncementEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement.AnnouncementLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement_;

@TransactionScoped
public class JpaAnnouncementRepository
    extends JpaAbstractRepository<Announcement, AnnouncementIdExt, AnnouncementLoadableField>
    implements AnnouncementRepository, AnnouncementQueryRepository {

  private final JpaAnnouncementSpecificationMapper specificationMapper;
  private final JpaAnnouncementSortRuleMapper sortRuleMapper;
  private final JpaAnnouncementProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaAnnouncementRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaAnnouncementSpecificationMapper specificationMapper,
      @Nonnull JpaAnnouncementSortRuleMapper sortRuleMapper,
      @Nonnull JpaAnnouncementProjectionBundle defaultProjectionBundle) {
    super(
        Announcement.class,
        AnnouncementSpecification::announcementIdIs,
        AnnouncementSpecification::announcementIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public @Nonnull CursoredPage<AnnouncementEntityDto> findAll(
      @Nonnull AnnouncementListQuery query) {
    return jpaUtils.findAll(
        query,
        specificationMapper,
        sortRuleMapper,
        defaultProjectionBundle,
        OptionalFieldsJob.from(query).build(),
        Announcement.class);
  }

  @Override
  protected @Nonnull EntityGraph<Announcement> toEntityGraph(
      @Nonnull Set<AnnouncementLoadableField> fieldsToLoad) {
    final EntityGraph<Announcement> graph = em.createEntityGraph(Announcement.class);
    for (AnnouncementLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case SPACE -> graph.addAttributeNode(Announcement_.space);
          };
    }
    return graph;
  }
}
