/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label;

import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.labelHasParentStatus;
import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.labelIdIsIn;
import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.labelNameContains;
import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.spaceOfTheLabelHasId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.FieldInclusions;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.CreateLabelRequest;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.GetLabelRequest;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.LabelFieldDto;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.LabelSortRuleDto.LabelSortFieldDto;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.ListLabelsRequest;
import org.codeberg.lorenzosm.core.application.dto.label.in.CreateLabelCommand;
import org.codeberg.lorenzosm.core.application.dto.label.in.GetLabelQuery;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSortRule;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSortRule.LabelSortField;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;

@Dependent
public class LabelRequestMapper {

  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final IdMapper idMapper;

  LabelRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull IdMapper idMapper) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.idMapper = idMapper;
  }

  @Nonnull
  CreateLabelCommand toCommand(@Nonnull CreateLabelRequest request) {
    return CreateLabelCommand.newBuilder()
        .spaceId(
            idMapper.toDomainThrowingOnInvalid(
                request.spaceId(), SpaceId::of, SpaceNotFoundException::new))
        .name(LabelName.of(request.name()))
        .description(
            request.description() != null ? LabelDescription.of(request.description()) : null)
        .parentLabelId(
            request.parentLabelId() != null
                ? idMapper.toDomainThrowingOnInvalid(
                    request.parentLabelId(), LabelId::of, LabelNotFoundException::new)
                : null)
        .build();
  }

  @Nonnull
  GetLabelQuery toQuery(@Nonnull GetLabelRequest request) {
    final LabelId labelId =
        idMapper.toDomainThrowingOnInvalid(
            request.labelId(), LabelId::of, LabelNotFoundException::new);
    return new GetLabelQuery(labelId);
  }

  @Nonnull
  Query<Label> toQuery(@Nonnull ListLabelsRequest request) {
    final var query = Query.<Label>newBuilder();

    // map filters
    final SpecificationBuilder<Label> filters = SpecificationBuilder.newBuilder();

    if (!request.labelIds().isEmpty()) {
      final Set<LabelId> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelId::of);
      filters.and(labelIdIsIn(labelIds));
    }
    if (request.spaceId() != null) {
      final SpaceId spaceId = idMapper.toDomainOrNull(request.spaceId(), SpaceId::of);
      if (spaceId != null) {
        filters.and(spaceOfTheLabelHasId(spaceId));
      }
    }
    if (request.nameContains() != null) {
      filters.and(labelNameContains(request.nameContains()));
    }
    if (request.hasParent() != null) {
      filters.and(labelHasParentStatus(request.hasParent()));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRule<Label> sortRule =
          sortRuleMapper.toDomain(request.sortRules(), LabelSortFieldDto.class, this::mapSortRule);
      if (sortRule != null) {
        query.sortBy(sortRule);
      }
    }

    // map field inclusions
    if (!request.fieldInclusions().isEmpty()) {
      final Set<Label.Field> fieldInclusions =
          request.fieldInclusions().stream().map(this::mapField).collect(Collectors.toSet());
      query.fieldInclusions(FieldInclusions.of(fieldInclusions));
    }

    // map pagination
    final Pagination pagination = paginationRequestMapper.toQuery(request.paginationRequest());
    query.pagination(pagination);

    return query.build();
  }

  private @Nonnull SingletonSortRule<Label> mapSortRule(
      @Nonnull LabelSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final LabelSortField labelSortField =
        switch (sortFieldDto) {
          case NAME -> LabelSortField.NAME;
          case CREATED_AT -> LabelSortField.CREATED_AT;
        };
    return new LabelSortRule(labelSortField, sortDirection);
  }

  private @Nonnull Label.Field mapField(@Nonnull LabelFieldDto fieldDto) {
    return switch (fieldDto) {
      case CHILDREN_LABELS -> Label.Field.CHILDREN_LABELS;
    };
  }
}
