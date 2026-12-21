/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification;

import jakarta.annotation.Nonnull;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Predicate;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;

/**
 * Represents a jpa-aware Specification.
 *
 * <p>The intent is to support combining pre-defined instances of {@link Predicate} in a way that
 * mirrors the persistence-agnostic {@link Specification}.
 */
@FunctionalInterface
public interface JpaSpecification<E extends BaseEntity<?>> {

  @Nonnull
  Predicate toCriteriaPredicate(
      @Nonnull From<?, E> root, @Nonnull CriteriaBuilder cb, @Nonnull JpaContext ctx);

  default @Nonnull JpaSpecification<E> and(@Nonnull JpaSpecification<E> that) {
    return (root, cb, ctx) -> {
      final Predicate p1 = this.toCriteriaPredicate(root, cb, ctx);
      final Predicate p2 = that.toCriteriaPredicate(root, cb, ctx);
      return cb.and(p1, p2);
    };
  }

  default @Nonnull JpaSpecification<E> or(@Nonnull JpaSpecification<E> that) {
    return (root, cb, ctx) -> {
      final Predicate p1 = this.toCriteriaPredicate(root, cb, ctx);
      final Predicate p2 = that.toCriteriaPredicate(root, cb, ctx);
      return cb.or(p1, p2);
    };
  }

  default @Nonnull JpaSpecification<E> negate() {
    return (root, cb, ctx) -> {
      final Predicate p = this.toCriteriaPredicate(root, cb, ctx);
      return cb.not(p);
    };
  }

  default @Nonnull JpaSpecification<E> when(@Nonnull JpaSpecification<E> antecedent) {
    return (root, cb, ctx) -> {
      final Predicate p2 = this.toCriteriaPredicate(root, cb, ctx);
      final Predicate p1 = antecedent.toCriteriaPredicate(root, cb, ctx);
      // (p1 => p2) iff (!p1 || p2)
      return cb.or(cb.not(p1), p2);
    };
  }
}
