/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query;

import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.function.BiFunction;
import org.apache.commons.lang3.function.TriFunction;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity;

public class JpaQuery<E extends AbstractBaseEntity> extends JpaAbstractQuery<E> {

  private final CriteriaQuery<E> cq;

  private JpaQuery(
      @Nonnull Class<E> entityType, @Nonnull EntityManager em, @Nonnull CriteriaQuery<E> cq) {
    super(entityType, em, cq);
    this.cq = cq;
  }

  public static <E extends AbstractBaseEntity> @Nonnull JpaQuery<E> from(
      @Nonnull Class<E> entityType, @Nonnull EntityManager em) {
    final CriteriaQuery<E> cq = em.getCriteriaBuilder().createQuery(entityType);
    return new JpaQuery<>(entityType, em, cq);
  }

  @Override
  public @Nonnull JpaQuery<E> filteringBy(
      @Nonnull TriFunction<From<?, E>, CriteriaBuilder, JpaContext, Predicate> filterSupplier) {
    super.filterInternal(filterSupplier);
    return this;
  }

  @Override
  public @Nonnull JpaQuery<E> sortingBy(
      @Nonnull BiFunction<Root<E>, JpaContext, JpaSortRules> sortRulesSupplier) {
    super.sortInternal(sortRulesSupplier);
    return this;
  }

  @Override
  public @Nonnull JpaQuery<E> setMaxResults(long limit) {
    super.setMaxResultsInternal(limit);
    return this;
  }

  public @Nonnull List<E> loadAll() {
    return getResultsList(cq);
  }
}
