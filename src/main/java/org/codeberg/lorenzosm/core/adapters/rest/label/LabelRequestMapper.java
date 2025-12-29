/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label;

import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.labelNameContains;
import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.spaceOfTheLabelHasId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.GetLabelRequest;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.ListLabelsRequest;
import org.codeberg.lorenzosm.core.application.dto.label.in.GetLabelQuery;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

@Dependent
public class LabelRequestMapper {

  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;

  LabelRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper) {
    this.paginationRequestMapper = paginationRequestMapper;}
      @Nonnull IdMapper idMapper) {
    this.idMapper = idMapper;

  @Nonnull
  GetLabelQuery toQuery(@Nonnull GetLabelRequest request) {
    final LabelId labelId;
    try {
      labelId = LabelId.of(request.labelId());
    } catch (InvalidEntityIdException e) {
      throw new LabelNotFoundException(request.labelId());
    }

    return new GetLabelQuery(labelId);
  }

  @Nonnull
  Query<Label> toQuery(@Nonnull ListLabelsRequest request) {
    final SpecificationBuilder<Label> filters = SpecificationBuilder.newBuilder();

    if (request.spaceId() != null) {
      final SpaceId spaceId = idMapper.toDomainOrNull(request.spaceId(), SpaceId::of);
      if (spaceId != null) {
        filters.and(spaceOfTheLabelHasId(spaceId));
      }
    }
    if (request.nameContains() != null) {
      filters.and(labelNameContains(request.nameContains()));
    }

    return Query.<Label>newBuilder()
        .filter(filters.build())
        .pagination(paginationRequestMapper.toQuery(request.paginationRequest()))
        .build();
  }
}
