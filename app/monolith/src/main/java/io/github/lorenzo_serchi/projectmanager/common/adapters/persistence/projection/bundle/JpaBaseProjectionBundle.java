/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.From;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaBaseProjector;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;

/** Used to group together projection and DTO/Cursor extraction/assembly. */
public interface JpaBaseProjectionBundle<
    E extends BaseEntity<?>,
    D extends EntityDto,
    C extends BaseCursor<?>,
    P extends JpaAbstractBaseProjection,
    F extends ListOptionalField,
    Q extends ListQuery<?, F, C>,
    X extends From<?, E>> {

  @Nonnull
  JpaBaseProjector<E, Q, F, P, X> getProjector();

  default @Nonnull P project(@Nonnull X entity, @Nullable Q query, @Nonnull JpaContext ctx) {
    return getProjector().project(entity, query, OptionalFieldsJob.of(emptySet()), ctx);
  }

  default @Nonnull P project(
      @Nonnull X entity,
      @Nullable Q query,
      @Nonnull OptionalFieldsJob<F> optionalFieldsJob,
      @Nonnull JpaContext ctx) {
    return getProjector().project(entity, query, optionalFieldsJob, ctx);
  }

  default @Nonnull P projectNonOptionalFields(@Nonnull X entity, @Nonnull JpaContext ctx) {
    return getProjector().projectNonOptionalFields(entity, ctx);
  }

  default @Nonnull P projectIncludingFields(
      @Nonnull X entity, @Nonnull JpaContext ctx, @Nonnull Set<F> fieldsToInclude) {
    return getProjector().projectIncludingFields(entity, ctx, fieldsToInclude);
  }

  @Nonnull
  TypeRef<P> getProjectionType();

  @Nonnull
  JpaTupleExtractor<D> getEntityDtoExtractor();

  default @Nonnull D extractEntityDto(
      @Nonnull JpaAbstractBaseProjection projection, @Nonnull Tuple tuple) {
    return getEntityDtoExtractor().extract(projection, tuple);
  }

  default @Nullable D extractEntityDtoOrNull(
      @Nullable JpaAbstractBaseProjection projection, @Nonnull Tuple tuple) {
    return getEntityDtoExtractor().extractOrNull(projection, tuple);
  }

  @Nonnull
  JpaCursorExtractor<C> getCursorExtractor();

  default @Nonnull C extractCursor(
      @Nonnull JpaAbstractBaseProjection projection,
      @Nonnull JpaSortRules sortRules,
      @Nonnull Tuple tuple) {
    return getCursorExtractor().extractCursor(projection, sortRules, tuple);
  }
}
