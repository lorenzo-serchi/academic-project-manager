/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelsPageDto } from '../generated/models/labels-page-dto';
import { Page } from '../../types/page';
import { Label } from '../../types/domain/label/label';
import { LabelResponseDto } from '../generated/models/label-response-dto';
import { LabelCapabilitiesDto } from '../generated/models/label-capabilities-dto';
import { LabelCapabilities } from '../../types/domain/label/label-capabilities';
import { LabelCreationCommand } from '../services/label/command/label-creation-command';
import { LabelFetchOptions } from '../services/label/query/label-fetch-options';
import { CreateLabel$Params } from '../generated/fn/labels/create-label';
import { LabelUpdateCommand } from '../services/label/command/label-update-command';
import { UpdateLabel$Params } from '../generated/fn/labels/update-label';
import { LabelFetchQuery } from '../services/label/query/label-fetch-query';
import { GetLabel$Params } from '../generated/fn/labels/get-label';
import { LabelListQuery } from '../services/label/query/label-list-query';
import { ListLabels$Params } from '../generated/fn/labels/list-labels';
import { LabelSortField, LabelSortRule } from '../services/label/query/label-sort-rule';
import { LabelSortRuleDto } from '../generated/models/label-sort-rule-dto';
import { LabelFetchOptionalField } from '../services/label/query/label-fetch-optional-field';
import { LabelFetchOptionalFieldDto } from '../generated/models/label-fetch-optional-field-dto';
import { LabelListOptionalField } from '../services/label/query/label-list-optional-field';
import { LabelListOptionalFieldDto } from '../generated/models/label-list-optional-field-dto';
import { LabelSortFieldDto } from '../generated/models/label-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';

export function toDomainLabelPage(pageDto: LabelsPageDto): Page<Label> {
  return toDomainPage(pageDto, labelDto => toDomainLabel({ label: labelDto }));
}

export function toDomainLabel({
  label: labelDto,
  capabilities: capabilitiesDto,
}: LabelResponseDto): Label {
  return {
    id: labelDto.id,
    name: labelDto.name,
    description: labelDto.description,
    createdAt: new Date(labelDto.createdAt),
    modifiedAt: labelDto.modifiedAt !== null ? new Date(labelDto.modifiedAt) : null,
    color: labelDto.color,
    childrenCount: labelDto.childrenCount,
    // Note: if the parentId is not a requested optional field, the label is treated as having no
    //  parent (regardless of whether it actually has one or not).
    parentId: labelDto.parentLabelId ?? null,
    spaceId: labelDto.spaceId,
    ancestors: labelDto.ancestors !== undefined ? toDomainLabelPage(labelDto.ancestors) : undefined,
    children: labelDto.children !== undefined ? toDomainLabelPage(labelDto.children) : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toDomainLabelCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainLabelCapabilities(
  capabilitiesDto: LabelCapabilitiesDto,
): LabelCapabilities {
  return {
    canChangeName: toDomainCapability(capabilitiesDto.canChangeName),
    canChangeDescription: toDomainCapability(capabilitiesDto.canChangeDescription),
    canChangeColor: toDomainCapability(capabilitiesDto.canChangeColor),
    canAddChildren: toDomainCapability(capabilitiesDto.canAddChildren),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
  };
}

export function toLabelCreationDto(
  creationCmd: LabelCreationCommand,
  fetchOptions?: LabelFetchOptions,
): CreateLabel$Params {
  return {
    body: {
      spaceId: creationCmd.spaceId,
      name: creationCmd.name,
      description: creationCmd.description,
      parentLabelId: creationCmd.parentLabelId,
      colorRgb: creationCmd.color,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toLabelUpdateDto(
  labelId: string,
  updateCmd: LabelUpdateCommand,
  fetchOptions?: LabelFetchOptions,
): UpdateLabel$Params {
  return {
    id: labelId,
    body: {
      name: updateCmd.name,
      description: updateCmd.description,
      color: updateCmd.color,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toLabelFetchDto(fetchQuery: LabelFetchQuery): GetLabel$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toLabelListDto(listQuery?: LabelListQuery): ListLabels$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    id_in: listQuery.idIn,
    id_not_in: listQuery.idNotIn,
    space_id: listQuery.spaceId,
    name_contains: listQuery.nameContains,
    name: listQuery.name,
    has_parent: listQuery.hasParent,
    parent_label_id: listQuery.parentLabelId,
    sort: toLabelSortRulesDto(listQuery.sortRules),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    ancestors_limit: listQuery.ancestorsLimit,
    children_limit: listQuery.childrenLimit,
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toLabelSortRulesDto(sortRules?: LabelSortRule[]): LabelSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case LabelSortField.Name:
            return LabelSortFieldDto.Name;
          case LabelSortField.CreatedAt:
            return LabelSortFieldDto.CreatedAt;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function toFetchOptionsDto(
  fetchOptions?: LabelFetchOptions,
): Omit<GetLabel$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    ancestors_limit: fetchOptions.ancestorsLimit,
    sort_children:
      fetchOptions.childrenSortRules !== undefined
        ? toLabelSortRulesDto(fetchOptions.childrenSortRules)
        : undefined,
    children_limit: fetchOptions.childrenLimit,
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: LabelFetchOptionalField,
): LabelFetchOptionalFieldDto {
  switch (optionalField) {
    case LabelFetchOptionalField.SpaceId:
      return LabelFetchOptionalFieldDto.SpaceId;
    case LabelFetchOptionalField.ParentId:
      return LabelFetchOptionalFieldDto.ParentId;
    case LabelFetchOptionalField.Ancestors:
      return LabelFetchOptionalFieldDto.Ancestors;
    case LabelFetchOptionalField.Children:
      return LabelFetchOptionalFieldDto.Children;
    case LabelFetchOptionalField.AncestorChildren:
      return LabelFetchOptionalFieldDto.AncestorChildren;
    case LabelFetchOptionalField.Capabilities:
      return LabelFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(optionalField: LabelListOptionalField): LabelListOptionalFieldDto {
  switch (optionalField) {
    case LabelListOptionalField.SpaceId:
      return LabelListOptionalFieldDto.SpaceId;
    case LabelListOptionalField.ParentId:
      return LabelListOptionalFieldDto.ParentId;
    case LabelListOptionalField.Ancestors:
      return LabelListOptionalFieldDto.Ancestors;
    case LabelListOptionalField.Children:
      return LabelListOptionalFieldDto.Children;
    case LabelListOptionalField.AncestorChildren:
      return LabelListOptionalFieldDto.AncestorChildren;
  }
}
