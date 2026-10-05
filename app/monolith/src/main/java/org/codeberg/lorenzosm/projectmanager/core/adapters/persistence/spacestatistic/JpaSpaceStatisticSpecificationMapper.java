/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacestatistic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic.SpaceStatisticId;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.BySpace;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.BySpaceDbIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.ByTypeIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_.SpaceStatisticId_;

@ApplicationScoped
public class JpaSpaceStatisticSpecificationMapper
    extends JpaBaseSpecificationMapper<SpaceStatistic, SpaceStatisticId> {

  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaSpaceStatisticSpecificationMapper(
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(SpaceStatistic.class);
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  @Override
  protected final @Nonnull JpaSpecification<SpaceStatistic> toJpaSpecification(
      @Nonnull LeafSpecification<SpaceStatistic> spec) {
    if (spec instanceof SpaceStatisticSpecification spaceStatisticSpecification) {
      return switch (spaceStatisticSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByTypeIn byTypeIn -> toJpa(byTypeIn);
        case BySpace bySpace -> toJpa(bySpace);
        case BySpaceDbIdIn bySpaceDbIdIn -> toJpa(bySpaceDbIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<SpaceStatistic> toJpa(@Nonnull ByIdIn s) {
    return (spaceStatistic, cb, ctx) ->
        spaceStatistic.get(SpaceStatistic_.spaceStatisticId).in(s.ids());
  }

  private @Nonnull JpaSpecification<SpaceStatistic> toJpa(@Nonnull ByTypeIn s) {
    return (spaceStatistic, cb, ctx) ->
        spaceStatistic
            .get(SpaceStatistic_.spaceStatisticId)
            .get(SpaceStatisticId_.type)
            .in(s.types());
  }

  private @Nonnull JpaSpecification<SpaceStatistic> toJpa(@Nonnull BySpace s) {
    return (spaceStatistic, cb, ctx) ->
        spaceStatistic
            .get(SpaceStatistic_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<SpaceStatistic> toJpa(@Nonnull BySpaceDbIdIn s) {
    return (spaceStatistic, cb, ctx) ->
        spaceStatistic.get(SpaceStatistic_.space).get(AbstractBaseEntity_.id).in(s.spaceDbIds());
  }
}
