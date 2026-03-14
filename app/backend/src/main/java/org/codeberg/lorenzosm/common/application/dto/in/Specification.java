/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.AndSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.NotSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.OrSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.WhenSpecification;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

/**
 * Represents a technology-agnostic Specification.
 *
 * <p>The intent is to hide the details of the persistence adapter from the rest of the application.
 *
 * <p>Each specification should implement the {@link LeafSpecification LeafSpecification<E>}
 * interface in order to define a propositional function.
 *
 * @see LeafSpecification
 */
public sealed interface Specification<E extends AbstractBaseEntity>
    permits AndSpecification,
        LeafSpecification,
        NotSpecification,
        OrSpecification,
        WhenSpecification {

  /** Combines this specification with the given one in a logical AND. */
  default @Nonnull Specification<E> and(@Nonnull Specification<E> other) {
    // minimal pruning
    if (this == FalseSpec.instance() || other == FalseSpec.instance()) {
      return FalseSpec.instance();
    }
    if (this == TrueSpec.instance()) {
      return other;
    }
    if (other == TrueSpec.instance()) {
      return this;
    }

    return new AndSpecification<>(this, other);
  }

  /** Combines this specification with the given one in a logical OR. */
  default @Nonnull Specification<E> or(@Nonnull Specification<E> other) {
    // minimal pruning
    if (this == TrueSpec.instance() || other == TrueSpec.instance()) {
      return TrueSpec.instance();
    }
    if (this == FalseSpec.instance()) {
      return other;
    }
    if (other == FalseSpec.instance()) {
      return this;
    }

    return new OrSpecification<>(this, other);
  }

  /** Negates this specification. */
  default @Nonnull Specification<E> negate() {
    return new NotSpecification<>(this);
  }

  /**
   * Combines this specification with the given one with a logical implication:
   * <pre>
   * {@code antecedent => this}
   */
  default @Nonnull Specification<E> when(@Nonnull Specification<E> antecedent) {
    // minimal pruning
    if (antecedent == FalseSpec.instance()) {
      return this;
    }
    if (this == FalseSpec.instance()) {
      return new NotSpecification<>(antecedent);
    }

    return new WhenSpecification<>(antecedent, this);
  }

  /**
   * Combines this specification with the given one with a logical implication:
   * <pre>
   * {@code this => consequent}
   */
  default @Nonnull Specification<E> then(@Nonnull Specification<E> consequent) {
    // minimal pruning
    if (this == FalseSpec.instance()) {
      return this;
    }
    if (consequent == FalseSpec.instance()) {
      return new NotSpecification<>(this);
    }

    return new WhenSpecification<>(this, consequent);
  }

  /**
   * Represents a propositional function (a filter to apply when fetching from the persistence
   * layer).
   *
   * <p>For instance, the following:
   *
   * <pre>{@code
   * record ByNameContains(String substring) implements LeafSpecification<Space> {}
   * }</pre>
   *
   * would define a propositional function (informally):
   *
   * <pre>{@code
   * P(x):"space.name contains x".
   * }</pre>
   *
   * <p>Implementation note: to aid in mapping, it is suggested to implement the specifications by
   * using an intermediary sealed interface.
   */
  non-sealed interface LeafSpecification<E extends AbstractBaseEntity> extends Specification<E> {}

  /** An always true specification. */
  final class TrueSpec<E extends AbstractBaseEntity> implements LeafSpecification<E> {

    private static final TrueSpec<?> INSTANCE = new TrueSpec<>();

    private TrueSpec() {}

    @SuppressWarnings("unchecked")
    public static <E extends AbstractBaseEntity> TrueSpec<E> instance() {
      return (TrueSpec<E>) INSTANCE;
    }
  }

  /** An always false specification. */
  final class FalseSpec<E extends AbstractBaseEntity> implements LeafSpecification<E> {

    private static final FalseSpec<?> INSTANCE = new FalseSpec<>();

    private FalseSpec() {}

    @SuppressWarnings("unchecked")
    public static <E extends AbstractBaseEntity> FalseSpec<E> instance() {
      return (FalseSpec<E>) INSTANCE;
    }
  }

  /** A specification combining the given ones in logical AND. */
  record AndSpecification<E extends AbstractBaseEntity>(
      Specification<E> left, Specification<E> right) implements Specification<E> {}

  /** A specification combining the given ones in logical OR. */
  record OrSpecification<E extends AbstractBaseEntity>(
      Specification<E> left, Specification<E> right) implements Specification<E> {}

  /** A specification negating the given one. */
  record NotSpecification<E extends AbstractBaseEntity>(Specification<E> negated)
      implements Specification<E> {}

  /** A specification combining the given ones in a logical implication. */
  record WhenSpecification<E extends AbstractBaseEntity>(
      Specification<E> antecedent, Specification<E> consequent) implements Specification<E> {}
}
