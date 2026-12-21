/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification;

import jakarta.annotation.Nonnull;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.AndSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.NotSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.OrSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.WhenSpecification;

/** Maps a {@link Specification} to a {@link JpaSpecification}. */
public abstract class JpaBaseSpecificationMapper<E extends BaseEntity<I>, I> {

  private Class<E> entityType;

  protected JpaBaseSpecificationMapper() {}

  protected JpaBaseSpecificationMapper(@Nonnull Class<E> entityType) {
    this.entityType = entityType;
  }

  public @Nonnull Predicate toCriteriaPredicate(
      @Nonnull Specification<E> specification,
      @Nonnull From<?, E> entity,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    return toCriteriaPredicateInternal(specification, entity, cb, ctx);
  }

  protected abstract @Nonnull JpaSpecification<E> toJpaSpecification(
      @Nonnull LeafSpecification<E> specification);

  protected final @Nonnull Subquery<I> getAllDbIdsMatching(
      @Nonnull Specification<E> specification,
      @Nonnull Function<Root<E>, Expression<I>> idPathSupplier,
      @Nonnull Class<I> idType,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    final Subquery<I> sq = ctx.subquery(idType);
    final Root<E> entity = sq.from(entityType);
    return sq.select(idPathSupplier.apply(entity))
        .where(toCriteriaPredicateInternal(specification, entity, cb, ctx));
  }

  protected final @Nonnull Predicate toCriteriaPredicateInternal(
      @Nonnull Specification<E> specification,
      @Nonnull From<?, E> entity,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    return toJpaSpecification(specification).toCriteriaPredicate(entity, cb, ctx);
  }

  // FIXME [performance] the input specification is being blindly mapped to the persistence-aware
  //  one: there is no normalization (e.g., to a DNF) or any simplification being done.
  //  One possible optimization is to combine every LeafSpecification of the same type. For
  //  instance, multiple TopicSpecification#BySpace would result in multiple subqueries; instead,
  //  combine their Specifications to produce a single TopicSpecification#BySpace.
  private @Nonnull JpaSpecification<E> toJpaSpecification(@Nonnull Specification<E> specification) {
    return switch (specification) {
      case AndSpecification<E>(Specification<E> left, Specification<E> right) -> {
        final JpaSpecification<E> p1 = toJpaSpecification(left);
        final JpaSpecification<E> p2 = toJpaSpecification(right);
        yield p1.and(p2);
      }
      case OrSpecification<E>(Specification<E> left, Specification<E> right) -> {
        final JpaSpecification<E> p1 = toJpaSpecification(left);
        final JpaSpecification<E> p2 = toJpaSpecification(right);
        yield p1.or(p2);
      }
      case WhenSpecification<E>(Specification<E> antecedent, Specification<E> consequent) -> {
        final JpaSpecification<E> p1 = toJpaSpecification(antecedent);
        final JpaSpecification<E> p2 = toJpaSpecification(consequent);
        yield p2.when(p1);
      }
      case NotSpecification<E>(Specification<E> s) -> toJpaSpecification(s).negate();
      case Specification.TrueSpec<E> ignored -> getConjunction();
      case Specification.FalseSpec<E> ignored -> getDisjunction();
      case Specification.LeafSpecification<E> leafSpecification ->
          toJpaSpecification(leafSpecification);
    };
  }

  private @Nonnull JpaSpecification<E> getConjunction() {
    return (root, cb, ctx) -> cb.conjunction();
  }

  private @Nonnull JpaSpecification<E> getDisjunction() {
    return (root, cb, ctx) -> cb.disjunction();
  }
}
