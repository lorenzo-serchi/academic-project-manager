/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.criteria.From;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;

@FunctionalInterface
public interface JpaBaseProjector<
    E extends BaseEntity<?>,
    Q extends ListQuery<?, F, ?>,
    F extends ListOptionalField,
    P extends JpaAbstractBaseProjection,
    X extends From<?, E>> {

  @Nonnull
  P project(
      @Nonnull X entityFrom,
      @Nullable Q query,
      @Nonnull OptionalFieldsJob<F> optionalFieldsJob,
      @Nonnull JpaContext ctx);

  default @Nonnull P projectNonOptionalFields(@Nonnull X entity, @Nonnull JpaContext ctx) {
    return project(entity, null, OptionalFieldsJob.of(emptySet()), ctx);
  }

  default @Nonnull P projectIncludingFields(
      @Nonnull X entity, @Nonnull JpaContext ctx, @Nonnull Set<F> fieldsToInclude) {
    return project(entity, null, OptionalFieldsJob.of(fieldsToInclude), ctx);
  }
}
