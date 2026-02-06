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
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

/**
 * Represents a jpa-aware Specification.
 *
 * <p>The intent is to support combining pre-defined instances of {@link Predicate} in a way that
 * mirrors the persistence-agnostic {@link Specification}.
 *
 */
@FunctionalInterface
public interface JpaSpecification<E extends AbstractBaseEntity> {

  @Nonnull
  Predicate toCriteriaPredicate(
      @Nonnull Root<E> root, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb);

  default @Nonnull JpaSpecification<E> and(@Nonnull JpaSpecification<E> other) {
    return (root, cq, cb) -> {
      final Predicate p1 = this.toCriteriaPredicate(root, cq, cb);
      final Predicate p2 = other.toCriteriaPredicate(root, cq, cb);
      return cb.and(p1, p2);
    };
  }

  default @Nonnull JpaSpecification<E> or(@Nonnull JpaSpecification<E> other) {
    return (root, cq, cb) -> {
      final Predicate p1 = this.toCriteriaPredicate(root, cq, cb);
      final Predicate p2 = other.toCriteriaPredicate(root, cq, cb);
      return cb.or(p1, p2);
    };
  }

  default @Nonnull JpaSpecification<E> negate() {
    return (root, cq, cb) -> {
      final Predicate p = this.toCriteriaPredicate(root, cq, cb);
      return cb.not(p);
    };
  }

  default @Nonnull JpaSpecification<E> when(@Nonnull JpaSpecification<E> antecedent) {
    return (root, cq, cb) -> {
      final Predicate p2 = this.toCriteriaPredicate(root, cq, cb);
      final Predicate p1 = antecedent.toCriteriaPredicate(root, cq, cb);
      // (p1 => p2) iff (!p1 || p2)
      return cb.or(cb.not(p1), p2);
    };
  }
}
