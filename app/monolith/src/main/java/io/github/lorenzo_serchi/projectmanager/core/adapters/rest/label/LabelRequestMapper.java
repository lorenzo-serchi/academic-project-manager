/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelHasName;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelHasParent;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelHasParentWithId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIdIsNotIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.spaceOfTheLabelHasId;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.command.LabelCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto.LabelSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule.LabelSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class LabelRequestMapper {

  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;

  LabelRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  LabelCreationCommand toCreationCommand(@Nonnull LabelCreationRequest request) {
    return LabelCreationCommand.newBuilder()
        .spaceId(
            idMapper.toDomainThrowingOnInvalid(
                request.spaceId(), SpaceIdExt::of, SpaceException::ofNotFound))
        .name(LabelName.of(request.name()))
        .description(LabelDescription.of(request.description()))
        .color(request.colorRgb() != null ? LabelColor.ofRgb(request.colorRgb()) : null)
        .parentLabelId(
            request.parentLabelId() != null
                ? idMapper.toDomainThrowingOnInvalid(
                    request.parentLabelId(), LabelIdExt::of, LabelException::ofNotFound)
                : null)
        .build();
  }

  @Nonnull
  LabelUpdateCommand toUpdateCommand(@Nonnull LabelDto currentLabel, @Nonnull JsonNode patch) {
    var update = LabelUpdateCommand.newBuilder(LabelIdExt.of(currentLabel.id()));
    jsonPatchUtil
        .applyMergePatch(LabelDto.class, currentLabel, patch)
        .forEachChangedField(
            (fieldName, patchedLabel) -> {
              switch (fieldName) {
                case LabelDto.NAME_KEY -> update.name(LabelName.of(patchedLabel.name()));
                case LabelDto.DESCRIPTION_KEY ->
                    update.description(LabelDescription.of(patchedLabel.description()));
                case LabelDto.COLOR_KEY -> update.color(LabelColor.ofRgb(patchedLabel.color()));
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  LabelFetchQuery toFetchQuery(@Nonnull String labelId) {
    return doToFetchQuery(LabelFetchRequest.ofDefault(labelId), null);
  }

  @Nonnull
  LabelFetchQuery toFetchQuery(@Nonnull LabelFetchRequest request, @Nullable UserIdExt subjectId) {
    return doToFetchQuery(request, subjectId);
  }

  @Nonnull
  LabelFetchOptions toFetchOptions(
      @Nonnull LabelFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  LabelListQuery toListQuery(@Nonnull LabelListRequest request) {
    final var query =
        LabelListQuery.newBuilder(
                paginationRequestMapper.toDomain(request.paginationOptions(), LabelCursor.class))
            .ancestorsLimit(request.listOptions().ancestorsLimit())
            .ancestorsSortRules(
                List.of(new LabelSortRule(LabelSortField.DEPTH, SortDirection.DESC)))
            .childrenLimit(request.listOptions().childrenLimit())
            .childrenSortRules(doMapSortRules(request.sortRules()));

    // map filters
    final Builder<Label> filters = Specification.newBuilder();

    if (!request.labelIds().isEmpty()) {
      final Set<LabelIdExt> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of);
      filters.and(labelIdIsIn(labelIds));
    }
    if (!request.excludedLabelIds().isEmpty()) {
      final Set<LabelIdExt> excludedLabelIds =
          idMapper.toDomainSkippingInvalid(request.excludedLabelIds(), LabelIdExt::of);
      filters.and(labelIdIsNotIn(excludedLabelIds));
    }
    if (request.spaceId() != null) {
      final SpaceIdExt spaceId = idMapper.toDomainOrNull(request.spaceId(), SpaceIdExt::of);
      if (spaceId != null) {
        filters.and(spaceOfTheLabelHasId(spaceId));
      }
    }
    if (request.nameContains() != null) {
      filters.and(labelNameContains(request.nameContains()));
    }
    if (request.name() != null) {
      final LabelName labelName = LabelName.of(request.name().toLowerCase());
      filters.and(labelHasName(labelName));
    }
    if (request.hasParent() != null) {
      filters.and(labelHasParent(request.hasParent()));
    }
    if (request.parentLabelId() != null) {
      final LabelIdExt labelId = idMapper.toDomainOrNull(request.parentLabelId(), LabelIdExt::of);
      if (labelId != null) {
        filters.and(labelHasParentWithId(labelId));
      }
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(doMapSortRules(request.sortRules()));
    }

    // map optional fields
    query.fieldsToInclude(
        request.listOptions().fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return query.build();
  }

  private @Nonnull LabelFetchQuery doToFetchQuery(
      @Nonnull LabelFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final LabelIdExt labelId =
        idMapper.toDomainThrowingOnInvalid(
            request.labelId(), LabelIdExt::of, LabelException::ofNotFound);
    return new LabelFetchQuery(labelId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull LabelFetchOptions doToFetchOptions(
      @Nonnull LabelFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return LabelFetchOptions.newBuilder()
        .childrenSortRules(mapSortRules(fetchOptionsDto.childrenSortRules()))
        .childrenLimit(fetchOptionsDto.childrenLimit())
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .ancestorsSortRules(List.of(new LabelSortRule(LabelSortField.DEPTH, SortDirection.DESC)))
        .ancestorsLimit(fetchOptionsDto.ancestorsLimit())
        .requesterUserId(requesterUserId)
        .build();
  }

  public @Nonnull List<LabelSortRule> mapSortRules(@Nonnull List<LabelSortRuleDto> sortRuleDtos) {
    return doMapSortRules(sortRuleDtos);
  }

  private @Nonnull List<LabelSortRule> doMapSortRules(
      @Nonnull List<LabelSortRuleDto> sortRuleDtos) {
    return sortRuleMapper.toDomain(sortRuleDtos, this::mapSortRule);
  }

  private @Nonnull LabelSortRule mapSortRule(
      @Nonnull LabelSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final LabelSortField labelSortField =
        switch (sortFieldDto) {
          case DEPTH -> LabelSortField.DEPTH;
          case NAME -> LabelSortField.NAME;
          case CREATED_AT -> LabelSortField.CREATED_AT;
        };
    return new LabelSortRule(labelSortField, sortDirection);
  }

  private @Nonnull LabelFetchOptionalField mapFetchOptionalField(
      @Nonnull LabelFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CAPABILITIES -> LabelFetchOptionalField.CAPABILITIES;
      case SPACE_ID -> LabelFetchOptionalField.SPACE_ID;
      case CHILDREN -> LabelFetchOptionalField.CHILDREN;
      case PARENT_ID -> LabelFetchOptionalField.PARENT_ID;
      case ANCESTORS -> LabelFetchOptionalField.ANCESTORS;
      case ANCESTOR_CHILDREN -> LabelFetchOptionalField.ANCESTOR_CHILDREN;
    };
  }

  private @Nonnull LabelListOptionalField mapListOptionalField(
      @Nonnull LabelListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case SPACE_ID -> LabelListOptionalField.SPACE_ID;
      case PARENT_ID -> LabelListOptionalField.PARENT_ID;
      case CHILDREN -> LabelListOptionalField.CHILDREN;
      case ANCESTORS -> LabelListOptionalField.ANCESTORS;
      case ANCESTOR_CHILDREN -> LabelListOptionalField.ANCESTOR_CHILDREN;
    };
  }
}
