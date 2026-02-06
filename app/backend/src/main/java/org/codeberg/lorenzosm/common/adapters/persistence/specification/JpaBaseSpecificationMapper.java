/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence.specification;

import jakarta.annotation.Nonnull;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.AndSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.NotSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.OrSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.WhenSpecification;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

/** Maps a {@link Specification} to a {@link JpaSpecification}. */
public abstract class JpaBaseSpecificationMapper<E extends AbstractBaseEntity> {

  public @Nonnull Predicate toCriteriaPredicate(
      @Nonnull Specification<E> specification,
      @Nonnull Root<E> entity,
      @Nonnull CriteriaQuery<?> cq,
      @Nonnull CriteriaBuilder cb) {
    final JpaSpecification<E> jpaSpecification = toJpaSpecification(specification);
    return jpaSpecification.toCriteriaPredicate(entity, cq, cb);
  }

  // FIXME: [performance] the input specification is being blindly mapped to the persistence-aware
  //  one: there is no normalization (e.g., to a DNF) or any simplification being done.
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
      case Specification.LeafSpecification<E> leafSpecification -> toJpaSpecification(leafSpecification);
    };
  }

  private @Nonnull JpaSpecification<E> getConjunction() {
    return (root, cq, cb) -> cb.conjunction();
  }

  private @Nonnull JpaSpecification<E> getDisjunction() {
    return (root, cq, cb) -> cb.disjunction();
  }

  protected abstract @Nonnull JpaSpecification<E> toJpaSpecification(
      @Nonnull LeafSpecification<E> specification);
}
