/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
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
import org.codeberg.lorenzosm.core.adapters.persistence.user.UserProjector;
import org.codeberg.lorenzosm.core.application.services.space.internal.SpaceEntityDto;
import org.codeberg.lorenzosm.core.application.services.space.internal.SpaceQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;

@TransactionScoped
public class JpaSpaceRepository extends JpaBaseRepository<Space>
    implements SpaceRepository, SpaceQueryRepository {

  private final UserProjector userProjector;

  @Inject
  public JpaSpaceRepository(
      @Nonnull JpaSpaceSpecificationMapper specificationMapper,
      @Nonnull JpaSpaceSortRuleMapper sortRuleMapper,
      @Nonnull UserProjector userProjector,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config) {
    super(specificationMapper, sortRuleMapper, Space.class, em, config);
    this.userProjector = userProjector;
  }

  @Override
  public Optional<Space> findById(
      @Nonnull SpaceId spaceId, @Nonnull EntityLoadStrategy<Space> loadStrategy) {
    final TypedQuery<Space> q =
        em.createQuery("""
                  SELECT s
                  FROM Space s
                  WHERE s.spaceId = :spaceId
                  """, Space.class)
            .setParameter("spaceId", spaceId);
    Space space = null;
    try {
      space = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(space);
  }

  @Override
  public boolean existsByName(@Nonnull SpaceName name) {
    return em.createQuery("""
            SELECT COUNT(s)
            FROM Space s
            WHERE s.name = :name
            """, Long.class)
        .setParameter("name", name)
        .getSingleResult()
        > 0;
  }

  @Override
  public @Nonnull CursoredPage<SpaceEntityDto> findAll(@Nonnull Query<Space> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<SpaceEntityDto> cq = cb.createQuery(SpaceEntityDto.class);

    // TODO: [performance] fetch a "descriptionSummary" instead of the full description
    final Root<Space> space = cq.from(Space.class);
    cq.select(
        cb.construct(
            SpaceEntityDto.class,
            space.get(AbstractBaseEntity_.id),
            space.get(Space_.spaceId),
            space.get(Space_.name),
            space.get(Space_.description),
            space.get(Space_.locked),
            space.get(Space_.discoverable),
            space.get(Space_.createdAt),
            userProjector.project(space.join(Space_.organizer).join(SpaceMember_.user), cb)));

    return super.findAll(space, query, cq, SpaceEntityDto::id);
  }
}
