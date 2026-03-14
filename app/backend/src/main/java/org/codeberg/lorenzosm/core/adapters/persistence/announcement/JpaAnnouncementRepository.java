/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.announcement;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.services.announcement.internal.AnnouncementEntityDto;
import org.codeberg.lorenzosm.core.application.services.announcement.internal.AnnouncementQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementRepository;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@TransactionScoped
public class JpaAnnouncementRepository extends JpaBaseRepository<Announcement, AnnouncementCursor>
    implements AnnouncementQueryRepository, AnnouncementRepository {

  @Inject
  public JpaAnnouncementRepository(
      @Nullable JpaAnnouncementSpecificationMapper specificationMapper,
      @Nullable JpaAnnouncementSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config) {
    super(specificationMapper, sortRuleMapper, Announcement.class, em, config);
  }

  @Override
  public Optional<Announcement> findById(
      @Nonnull AnnouncementId announcementId,
      @Nonnull EntityLoadStrategy<Announcement> loadStrategy) {
    final TypedQuery<Announcement> q =
        em.createQuery("""
                  SELECT a
                  FROM Announcement a
                  WHERE a.announcementId = :announcementId
                  """, Announcement.class)
            .setParameter("announcementId", announcementId);
    Announcement announcement = null;
    try {
      announcement = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(announcement);
  }

  @Override
  public @Nonnull CursoredPage<AnnouncementEntityDto> findAll(
      @Nonnull Query<Announcement, AnnouncementCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<AnnouncementEntityDto> cq = cb.createQuery(AnnouncementEntityDto.class);
    final Root<Announcement> announcement = cq.from(Announcement.class);
    cq.select(
        cb.construct(
            AnnouncementEntityDto.class,
            announcement.get(AbstractBaseEntity_.id),
            announcement.get(Announcement_.announcementId),
            announcement.join(Announcement_.space).get(Space_.spaceId),
            announcement.get(Announcement_.title),
            announcement.get(Announcement_.message),
            announcement.get(Announcement_.createdAt),
            announcement.get(Announcement_.modifiedAt)));
    return super.findAll(
        announcement, query, cq, a -> new AnnouncementCursor(a.id(), a.createdAt()));
  }
}
