/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.specification;

import jakarta.annotation.Nonnull;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.AndSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.NotSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.OrSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.WhenSpecification;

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
public sealed interface Specification<E extends BaseEntity<?>>
    permits AndSpecification,
        LeafSpecification,
        NotSpecification,
        OrSpecification,
        WhenSpecification {

  static <E extends BaseEntity<?>> @Nonnull Builder<E> newBuilder() {
    return new Builder<>(TrueSpec.instance());
  }

  static <E extends BaseEntity<?>> @Nonnull Builder<E> newBuilder(
      @Nonnull Specification<E> specification) {
    return new Builder<>(specification);
  }

  static <E extends BaseEntity<?>> @Nonnull Specification<E> allHold(
      @Nonnull List<Specification<E>> specifications) {
    if (specifications.isEmpty()) {
      return TrueSpec.instance();
    } else {
      Specification<E> result = TrueSpec.instance();
      for (Specification<E> spec : specifications) {
        result = new AndSpecification<>(result, spec);
      }
      return result;
    }
  }

  static <E extends BaseEntity<?>> @Nonnull Specification<E> bothHold(
      @Nonnull Specification<E> first, @Nonnull Specification<E> second) {
    return new AndSpecification<>(first, second);
  }

  static <E extends BaseEntity<?>> @Nonnull Specification<E> either(
      @Nonnull Specification<E> first, @Nonnull Specification<E> second) {
    return new OrSpecification<>(first, second);
  }

  // for readability
  static <E extends BaseEntity<?>> @Nonnull Specification<E> whenever(
      @Nonnull Specification<E> spec) {
    return spec;
  }

  // for readability
  static <E extends BaseEntity<?>> @Nonnull Specification<E> not(@Nonnull Specification<E> spec) {
    return spec.negate();
  }

  /** Combines this specification with the given one in a logical AND. */
  default @Nonnull Specification<E> and(@Nonnull Specification<E> that) {
    // minimal pruning
    if (this == FalseSpec.instance() || that == FalseSpec.instance()) {
      return FalseSpec.instance();
    }
    if (this == TrueSpec.instance()) {
      return that;
    }
    if (that == TrueSpec.instance()) {
      return this;
    }

    return new AndSpecification<>(this, that);
  }

  /** Combines this specification with the given one in a logical OR. */
  default @Nonnull Specification<E> or(@Nonnull Specification<E> that) {
    // minimal pruning
    if (this == TrueSpec.instance() || that == TrueSpec.instance()) {
      return TrueSpec.instance();
    }
    if (this == FalseSpec.instance()) {
      return that;
    }
    if (that == FalseSpec.instance()) {
      return this;
    }

    return new OrSpecification<>(this, that);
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
  non-sealed interface LeafSpecification<E extends BaseEntity<?>> extends Specification<E> {}

  /** An always true specification. */
  final class TrueSpec<E extends BaseEntity<?>> implements LeafSpecification<E> {

    private static final TrueSpec<?> INSTANCE = new TrueSpec<>();

    private TrueSpec() {}

    @SuppressWarnings("unchecked")
    public static <E extends BaseEntity<?>> TrueSpec<E> instance() {
      return (TrueSpec<E>) INSTANCE;
    }
  }

  /** An always false specification. */
  final class FalseSpec<E extends BaseEntity<?>> implements LeafSpecification<E> {

    private static final FalseSpec<?> INSTANCE = new FalseSpec<>();

    private FalseSpec() {}

    @SuppressWarnings("unchecked")
    public static <E extends BaseEntity<?>> FalseSpec<E> instance() {
      return (FalseSpec<E>) INSTANCE;
    }
  }

  /** A specification combining the given ones in logical AND. */
  record AndSpecification<E extends BaseEntity<?>>(Specification<E> left, Specification<E> right)
      implements Specification<E> {}

  /** A specification combining the given ones in logical OR. */
  record OrSpecification<E extends BaseEntity<?>>(Specification<E> left, Specification<E> right)
      implements Specification<E> {}

  /** A specification negating the given one. */
  record NotSpecification<E extends BaseEntity<?>>(Specification<E> negated)
      implements Specification<E> {}

  /** A specification combining the given ones in a logical implication. */
  record WhenSpecification<E extends BaseEntity<?>>(
      Specification<E> antecedent, Specification<E> consequent) implements Specification<E> {}

  final class Builder<E extends BaseEntity<?>> {
    private Specification<E> specification;

    Builder(@Nonnull Specification<E> specification) {
      this.specification = specification;
    }

    public Builder<E> and(@Nonnull Specification<E> that) {
      specification = specification.and(that);
      return this;
    }

    public Builder<E> or(@Nonnull Specification<E> that) {
      specification = specification.or(that);
      return this;
    }

    public Builder<E> negate() {
      specification = specification.negate();
      return this;
    }

    public Builder<E> when(@Nonnull Specification<E> antecedent) {
      specification = specification.when(antecedent);
      return this;
    }

    public Specification<E> build() {
      return specification;
    }
  }
}
