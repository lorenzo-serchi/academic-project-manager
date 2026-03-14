/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.OrSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.TrueSpec;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public class SpecificationBuilder<E extends AbstractBaseEntity> {

  private Specification<E> specification;

  private SpecificationBuilder(@Nonnull Specification<E> specification) {
    this.specification = specification;
  }

  public static <E extends AbstractBaseEntity> SpecificationBuilder<E> newBuilder() {
    return new SpecificationBuilder<>(TrueSpec.instance());
  }

  public static <E extends AbstractBaseEntity> SpecificationBuilder<E> newBuilder(
      @Nonnull Specification<E> specification) {
    return new SpecificationBuilder<>(specification);
  }

  public static <E extends AbstractBaseEntity> Specification<E> either(
      @Nonnull Specification<E> first, @Nonnull Specification<E> second) {
    return new OrSpecification<>(first, second);
  }

  // for readability
  public static <E extends AbstractBaseEntity> Specification<E> whenever(
      @Nonnull Specification<E> spec) {
    return spec;
  }

  public SpecificationBuilder<E> and(@Nonnull Specification<E> other) {
    specification = specification.and(other);
    return this;
  }

  public SpecificationBuilder<E> or(@Nonnull Specification<E> other) {
    specification = specification.or(other);
    return this;
  }

  public SpecificationBuilder<E> negate() {
    specification = specification.negate();
    return this;
  }

  public SpecificationBuilder<E> when(@Nonnull Specification<E> antecedent) {
    specification = specification.when(antecedent);
    return this;
  }

  public Specification<E> build() {
    return specification;
  }
}
