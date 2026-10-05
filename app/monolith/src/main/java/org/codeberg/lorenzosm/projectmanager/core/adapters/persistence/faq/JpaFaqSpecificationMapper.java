/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.label.JpaLabelSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqLabelAssignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.ByAssignedLabel;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.ByDbIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.ByDrafted;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.BySpace;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.BySpaceDbIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.ByTextSearch;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification.ByTombstoned;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq_;

@ApplicationScoped
public class JpaFaqSpecificationMapper extends JpaBaseSpecificationMapper<Faq, Long> {

  private final JpaUtils jpaUtils;
  private final JpaLabelSpecificationMapper jpaLabelSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaFaqSpecificationMapper(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaLabelSpecificationMapper jpaLabelSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Faq.class);
    this.jpaUtils = jpaUtils;
    this.jpaLabelSpecificationMapper = jpaLabelSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getFaqDbIdsMatching(
      @Nonnull Specification<Faq> faqSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        faqSpecification, faq -> faq.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Faq> toJpaSpecification(
      @Nonnull LeafSpecification<Faq> spec) {
    if (spec instanceof FaqSpecification faqSpecification) {
      return switch (faqSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByTextSearch byTextSearch -> toJpa(byTextSearch);
        case ByDrafted byDrafted -> toJpa(byDrafted);
        case ByAssignedLabel byAssignedLabel -> toJpa(byAssignedLabel);
        case BySpace bySpace -> toJpa(bySpace);
        case BySpaceDbIdIn bySpaceDbIdIn -> toJpa(bySpaceDbIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByIdIn s) {
    return (faq, cb, ctx) -> faq.get(Faq_.faqId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByDbIdIn s) {
    return (faq, cb, ctx) -> faq.get(AbstractBaseEntity_.id).in(s.faqDbIds());
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByTombstoned s) {
    return (faq, cb, ctx) ->
        s.value() ? faq.get(Faq_.tombstonedAt).isNotNull() : faq.get(Faq_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByTextSearch s) {
    return (faq, cb, ctx) -> jpaUtils.matchTextSearchQuery(faq.get(Faq_.searchVector), s.value());
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByDrafted s) {
    return (faq, cb, ctx) -> cb.equal(faq.get(Faq_.drafted), s.value());
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByAssignedLabel s) {
    return (faq, cb, ctx) ->
        ctx.join(faq, Faq_.labelAssignments, JoinType.LEFT)
            .get(FaqLabelAssignment_.label)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaLabelSpecificationMapper.getLabelAndDescendantDbIdsMatching(
                    s.labelSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull BySpace s) {
    return (faq, cb, ctx) ->
        faq.get(Faq_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull BySpaceDbIdIn s) {
    return (faq, cb, ctx) -> faq.get(Faq_.space).get(AbstractBaseEntity_.id).in(s.spaceDbIds());
  }
}
