/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.criteria.CommonAbstractCriteria;
import jakarta.persistence.criteria.CriteriaDelete;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.MapJoin;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.SetJoin;
import jakarta.persistence.criteria.Subquery;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.MapAttribute;
import jakarta.persistence.metamodel.SetAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;

/**
 * Provides a context to enable reusing joins and roots.
 *
 * <p>Without this, joins would be created anew every time a projector, specification mapper, or
 * sort rule mapper required one (cartesian explosion would be exacerbated).
 *
 * @see JpaProjectionBundle
 * @see JpaBaseSpecificationMapper
 * @see JpaAbstractSortRuleMapper
 */
public final class JpaContext {
  private final CommonAbstractCriteria commonAbstractCriteria;
  private final CriteriaQuery<?> cq;
  private final Map<RootId, Root<?>> roots = new HashMap<>();
  private final Map<JoinId, Join<?, ?>> joins = new HashMap<>();

  private JpaContext(@Nullable CriteriaQuery<?> cq, @Nullable CriteriaDelete<?> cd) {
    this.commonAbstractCriteria = Objects.requireNonNull(cq != null ? cq : cd);
    this.cq = cq;
  }

  /** Build a context from a {@link CriteriaQuery}. */
  public static @Nonnull JpaContext from(@Nonnull CriteriaQuery<?> cq) {
    return new JpaContext(Objects.requireNonNull(cq), null);
  }

  /**
   * Build a context from a {@link CriteriaDelete}.
   *
   * <p>Not all methods may be available.
   *
   * @see #from(Class)
   */
  public static @Nonnull JpaContext from(@Nonnull CriteriaDelete<?> cd) {
    return new JpaContext(null, Objects.requireNonNull(cd));
  }

  /**
   * Create and add a query root corresponding to the given entity, forming a cartesian product with
   * any existing roots. If a query root with the provided {@code type} exists, then it is returned
   * instead.
   *
   * @see CriteriaQuery#from(Class)
   * @throws IllegalStateException if the context is not built with a {@code CriteriaQuery}
   */
  @SuppressWarnings("unchecked")
  public <T> @Nonnull Root<T> from(@Nonnull Class<T> type) {
    if (cq == null) {
      throw new IllegalStateException("Cannot add a root.");
    }
    final RootId rootId = new RootId(type, null);
    return (Root<T>) roots.computeIfAbsent(rootId, i -> cq.from(type));
  }

  public <T> @Nonnull Root<T> fromNew(@Nonnull Class<T> type, @Nonnull String alias) {
    if (cq == null) {
      throw new IllegalStateException("Cannot add a root.");
    }
    final RootId rootId = new RootId(type, alias);
    if (roots.containsKey(rootId)) {
      throw new IllegalArgumentException("Root with alias " + alias + " already exists");
    }
    final Root<T> newRoot = cq.from(type);
    roots.put(rootId, newRoot);
    return newRoot;
  }

  @SuppressWarnings("unchecked")
  public <T> @Nonnull Root<T> fromExisting(@Nonnull Class<T> type, @Nonnull String alias) {
    if (cq == null) {
      throw new IllegalStateException("Cannot add a root.");
    }
    final RootId rootId = new RootId(type, alias);
    if (!roots.containsKey(rootId)) {
      throw new IllegalArgumentException("No root exists with alias '" + alias + "'");
    }
    return (Root<T>) roots.get(rootId);
  }

  public <T> @Nonnull Subquery<T> subquery(@Nonnull Class<T> type) {
    return commonAbstractCriteria.subquery(type);
  }

  public <X, Y> Join<X, Y> join(
      @Nonnull From<?, X> from,
      @Nonnull SingularAttribute<? super X, Y> attribute,
      @Nonnull JoinType joinType) {
    return doJoin(from, attribute, joinType);
  }

  public <X, Y> Join<X, Y> join(
      @Nonnull From<?, X> from, @Nonnull SingularAttribute<? super X, Y> attribute) {
    return doJoin(from, attribute, null);
  }

  private <X, Y> Join<X, Y> doJoin(
      @Nonnull From<?, X> from,
      @Nonnull SingularAttribute<? super X, Y> attribute,
      @Nullable JoinType type) {
    return doJoin(
        from,
        () -> type == null ? from.join(attribute) : from.join(attribute, type),
        attribute,
        type);
  }

  public <X, Y> SetJoin<X, Y> join(
      @Nonnull From<?, X> from,
      @Nonnull SetAttribute<? super X, Y> attribute,
      @Nonnull JoinType type) {
    return doJoin(from, attribute, type);
  }

  public <X, Y> SetJoin<X, Y> join(
      @Nonnull From<?, X> from, @Nonnull SetAttribute<? super X, Y> attribute) {
    return doJoin(from, attribute, null);
  }

  @SuppressWarnings("unchecked")
  private <X, Y> SetJoin<X, Y> doJoin(
      @Nonnull From<?, X> from,
      @Nonnull SetAttribute<? super X, Y> attribute,
      @Nullable JoinType type) {
    return (SetJoin<X, Y>)
        doJoin(
            from,
            () -> type == null ? from.join(attribute) : from.join(attribute, type),
            attribute,
            type);
  }

  /**
   * Produces a {@code MapJoin} to the provided {@code attribute} and limits the result to those
   * where the target has the provided {@code key}. An existing {@code MapJoin} is returned if it
   * has the same key.
   *
   * @see MapJoin
   */
  public <X, K, V> MapJoin<X, K, V> joinOnKey(
      @Nonnull From<?, X> from,
      @Nonnull MapAttribute<? super X, K, V> attribute,
      @Nonnull K key,
      @Nonnull JoinType joinType) {
    return doJoinOnKey(from, attribute, key, joinType);
  }

  /**
   * Produces a {@code MapJoin} to the provided {@code attribute} and limits the result to those
   * where the target has the provided {@code key}. An existing {@code MapJoin} is returned if it
   * has the same key.
   *
   * @see MapJoin
   */
  public <X, K, V> MapJoin<X, K, V> joinOnKey(
      @Nonnull From<?, X> from, @Nonnull MapAttribute<? super X, K, V> attribute, @Nonnull K key) {
    return doJoinOnKey(from, attribute, key, null);
  }

  public <X, K, V> MapJoin<X, K, V> join(
      @Nonnull From<?, X> from,
      @Nonnull MapAttribute<? super X, K, V> attribute,
      @Nonnull JoinType joinType) {
    return doJoin(from, attribute, joinType);
  }

  public <X, K, V> MapJoin<X, K, V> join(
      @Nonnull From<?, X> from, @Nonnull MapAttribute<? super X, K, V> attribute) {
    return doJoin(from, attribute, null);
  }

  @SuppressWarnings("unchecked")
  private <X, K, V> MapJoin<X, K, V> doJoin(
      @Nonnull From<?, X> from,
      @Nonnull MapAttribute<? super X, K, V> attribute,
      @Nullable JoinType type) {
    return (MapJoin<X, K, V>)
        doJoin(
            from,
            () -> type == null ? from.join(attribute) : from.join(attribute, type),
            attribute,
            type);
  }

  @SuppressWarnings("unchecked")
  private <X, K, V> MapJoin<X, K, V> doJoinOnKey(
      @Nonnull From<?, X> from,
      @Nonnull MapAttribute<? super X, K, V> attribute,
      @Nonnull K discriminator,
      @Nullable JoinType type) {
    final JoinId joinId = JoinId.of(from, attribute, type, discriminator);
    final MapJoin<X, K, V> existingJoin = (MapJoin<X, K, V>) joins.get(joinId);
    if (existingJoin != null) {
      existingJoin.on(existingJoin.key().equalTo(discriminator));
      return existingJoin;
    } else {
      final MapJoin<X, K, V> newJoin =
          type == null ? from.join(attribute) : from.join(attribute, type);
      newJoin.on(newJoin.key().equalTo(discriminator));
      joins.put(joinId, newJoin);
      return newJoin;
    }
  }

  @SuppressWarnings("unchecked")
  private <X, Y> Join<X, Y> doJoin(
      @Nonnull From<?, X> from,
      @Nonnull Supplier<Join<?, ?>> joinFactory,
      @Nonnull Attribute<? super X, Y> attribute,
      @Nullable JoinType type) {
    final JoinId joinId = JoinId.of(from, attribute, type, null);
    return (Join<X, Y>) joins.computeIfAbsent(joinId, i -> joinFactory.get());
  }

  private record RootId(@Nonnull Class<?> type, @Nullable Object discriminator) {
    private RootId {
      Objects.requireNonNull(type);
    }
  }

  private record JoinId(
      @Nonnull From<?, ?> from,
      @Nonnull Class<?> attributeType,
      @Nonnull String attributeName,
      @Nullable JoinType joinType,
      @Nullable Object discriminator) {
    private JoinId {
      Objects.requireNonNull(from);
      Objects.requireNonNull(attributeType);
      Objects.requireNonNull(attributeName);
    }

    static @Nonnull JoinId of(
        @Nonnull From<?, ?> from,
        @Nonnull Attribute<?, ?> attribute,
        @Nullable JoinType joinType,
        @Nullable Object discriminator) {
      return new JoinId(
          from, attribute.getJavaType(), attribute.getName(), joinType, discriminator);
    }
  }
}
