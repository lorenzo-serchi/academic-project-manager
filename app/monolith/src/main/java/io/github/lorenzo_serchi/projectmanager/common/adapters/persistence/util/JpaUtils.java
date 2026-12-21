/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import org.apache.commons.lang3.function.TriFunction;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.SearchVector;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;

public interface JpaUtils {

  <E extends BaseEntity<?>> void add(@Nonnull E entity);

  <E extends BaseEntity<?>> void addAll(@Nonnull Set<E> entities, int jdbcBatchSize);

  <E extends BaseEntity<?>> void remove(@Nonnull E entity);

  <E extends BaseEntity<?>> void removeAll(@Nonnull Set<E> entities, int jdbcBatchSize);

  <E extends BaseEntity<?>> void removeAllBy(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper);

  @Nonnull
  <E extends BaseEntity<?>, F extends EntityLoadableField> Optional<E> loadBy(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull EntityLoadStrategy<F> loadStrategy,
      @Nullable Supplier<Specification<E>> tombstonedSpecification,
      @Nonnull Function<Set<F>, EntityGraph<E>> toEntityGraphMapper);

  @Nonnull
  <E extends BaseEntity<?>, F extends EntityLoadableField> Set<E> loadAll(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull EntityLoadStrategy<F> loadStrategy,
      @Nullable Supplier<Specification<E>> tombstonedSpecification,
      @Nonnull Function<Set<F>, EntityGraph<E>> toEntityGraphMapper);

  <
          E extends BaseEntity<?>,
          D extends EntityDto,
          F extends ListOptionalField,
          C extends BaseCursor<?>,
          P extends JpaAbstractBaseProjection,
          Q extends ListQuery<E, F, C>>
      @Nonnull CursoredPage<D> findAll(
          @Nonnull Q query,
          @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
          @Nullable JpaAbstractSortRuleMapper<E, C> sortRuleMapper,
          @Nonnull JpaProjectionBundle<E, D, C, P, F, Q> projectionBundle,
          @Nullable OptionalFieldsJob<F> optionalFieldsJob,
          @Nonnull Class<E> entityType);

  default <
          I,
          E extends BaseEntity<I>,
          D extends EntityDto,
          F extends ListOptionalField,
          C extends BaseCursor<I>,
          P extends JpaAbstractBaseProjection,
          Q extends ListQuery<E, F, C>>
      @Nonnull CursoredPage<D> findAll(
          @Nonnull Q query,
          @Nonnull JpaBaseSpecificationMapper<E, I> specificationMapper,
          @Nullable JpaAbstractSortRuleMapper<E, C> sortRuleMapper,
          @Nonnull JpaProjectionBundle<E, D, C, P, F, Q> projectionBundle,
          @Nonnull Class<E> entityType) {
    return findAll(
        query,
        specificationMapper,
        sortRuleMapper,
        projectionBundle,
        OptionalFieldsJob.of(emptySet()),
        entityType);
  }

  <
          E extends AbstractBaseEntity,
          D extends EntityDto,
          F extends ListOptionalField,
          C extends BaseCursor<Long>,
          P extends JpaAbstractBaseProjection,
          Q extends ListQuery<E, F, C>>
      @Nonnull Map<Long, CursoredPage<D>> findAllGroupedBy(
          @Nonnull TriFunction<From<?, E>, From<?, E>, JpaContext, Predicate> keyValueJoinCondition,
          @Nullable Specification<E> keySpecification,
          @Nullable Specification<E> valueSpecification,
          @Nonnull JpaBaseSpecificationMapper<E, Long> specificationMapper,
          @Nonnull List<? extends SortRule> valueSortRules,
          @Nonnull JpaAbstractSortRuleMapper<E, C> sortRuleMapper,
          @Nonnull JpaProjectionBundle<E, D, C, P, F, Q> projectionBundle,
          @Nonnull Supplier<C> cursorSupplier,
          long limitPerPage,
          @Nonnull Class<E> entityType);

  <E extends BaseEntity<?>> long countBy(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull Tombstoned tombstoned,
      @Nullable Supplier<Specification<E>> tombstonedSpecification);

  @Nonnull
  Expression<String> truncateWithEllipsis(
      @Nonnull Expression<String> text, @Nullable Integer cutoff);

  @Nonnull
  String getSubstringPattern(@Nonnull String substring, char escapeChar, boolean lowercase);

  @Nonnull
  Expression<Double> textSearchQueryRelevance(
      @Nonnull Path<SearchVector> searchVector, @Nonnull String textSearchQuery);

  @Nonnull
  Predicate matchTextSearchQuery(
      @Nonnull Path<SearchVector> searchVector, @Nonnull String textSearchQuery);

  @Nonnull
  Expression<Double> trigramSimilarity(@Nonnull Path<String> indexedColumn, @Nonnull String query);

  @Nonnull
  Expression<String> highlightMatchingText(
      @Nonnull Expression<String> target,
      @Nonnull String textSearchQuery,
      @Nonnull HeadlineOptions options);

  @Nonnull
  Expression<String> escapePattern(@Nonnull Expression<String> pattern);

  @Nonnull
  Predicate isDescendantOfOrEqualTo(
      @Nonnull Path<DefaultTreeNodePath> target, @Nonnull Path<DefaultTreeNodePath> ancestor);

  @Nonnull
  Predicate isAncestorOfOrEqualTo(
      @Nonnull Path<DefaultTreeNodePath> target, @Nonnull Path<DefaultTreeNodePath> ancestor);

  @Nonnull
  Predicate isDescendantOfOrEqualToAny(
      @Nonnull Path<DefaultTreeNodePath> target,
      @Nonnull Subquery<DefaultTreeNodePath> descendants);

  @Nonnull
  Predicate isDescendantOf(
      @Nonnull Path<DefaultTreeNodePath> target, @Nonnull Expression<DefaultTreeNodePath> ancestor);

  @Nonnull
  Predicate isAncestorOfOrEqualToAny(
      @Nonnull Path<DefaultTreeNodePath> target,
      @Nonnull Subquery<DefaultTreeNodePath> descendants);

  @Nonnull
  Predicate isAncestorOf(
      @Nonnull Path<DefaultTreeNodePath> target,
      @Nonnull Expression<DefaultTreeNodePath> descendant);
}
