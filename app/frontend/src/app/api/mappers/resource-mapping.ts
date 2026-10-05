/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResourcesPageDto } from '../generated/models/resources-page-dto';
import { Page } from '../../types/page';
import { Resource } from '../../types/domain/resource/resource';
import { ResourceResponseDto } from '../generated/models/resource-response-dto';
import { ResourceCapabilitiesDto } from '../generated/models/resource-capabilities-dto';
import { ResourceCapabilities } from '../../types/domain/resource/resource-capabilities';
import { ResourceCreationCommand } from '../services/resource/command/resource-creation-command';
import { ResourceFetchOptions } from '../services/resource/query/resource-fetch-options';
import { CreateResource$Params } from '../generated/functions';
import { ResourceUpdateCommand } from '../services/resource/command/resource-update-command';
import { UpdateResource$Params } from '../generated/fn/resources/update-resource';
import { ResourceFetchQuery } from '../services/resource/query/resource-fetch-query';
import { GetResource$Params } from '../generated/fn/resources/get-resource';
import { ResourceListQuery } from '../services/resource/query/resource-list-query';
import { ListResources$Params } from '../generated/fn/resources/list-resources';
import { extension as getExtensionForMediaType } from 'mime-types';
import { ResourceFetchOptionalField } from '../services/resource/query/resource-fetch-optional-field';
import { ResourceFetchOptionalFieldDto } from '../generated/models/resource-fetch-optional-field-dto';
import { ResourceListOptionalField } from '../services/resource/query/resource-list-optional-field';
import { ResourceListOptionalFieldDto } from '../generated/models/resource-list-optional-field-dto';
import { ResourceSortField, ResourceSortRule } from '../services/resource/query/resource-sort-rule';
import { ResourceSortRuleDto } from '../generated/models/resource-sort-rule-dto';
import { FolderType } from '../../types/domain/resource/folder-type';
import { FolderTypeDto } from '../generated/models/folder-type-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainLabelPage, toLabelSortRulesDto } from './label-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { ResourceSortFieldDto } from '../generated/models';
import { toDomainSpaceMember } from './space-member-mapping';

export function toDomainResourcePage(pageDto: ResourcesPageDto): Page<Resource> {
  return toDomainPage(pageDto, resourceDto => toDomainResource({ resource: resourceDto }));
}

export function toDomainResource({
  resource: resourceDto,
  capabilities: capabilitiesDto,
}: ResourceResponseDto): Resource {
  return {
    id: resourceDto.id,
    folder: resourceDto.folder,
    folderType: resourceDto.folderType !== null ? toDomainFolderType(resourceDto.folderType) : null,
    name: resourceDto.name,
    nameWithExtension: resourceDto.folder
      ? resourceDto.name
      : getFileNameWithExtension(resourceDto.name, resourceDto.mediaType),
    path: resourceDto.path.split('/').filter(s => s.length !== 0),
    fullPath: [...resourceDto.path.split('/').filter(s => s.length != 0), resourceDto.name],
    fullPathWithExtension: resourceDto.folder
      ? (() => {
          const folderPath = resourceDto.path + resourceDto.name;
          return folderPath.endsWith('/') ? folderPath : folderPath + '/';
        })()
      : resourceDto.path + getFileNameWithExtension(resourceDto.name, resourceDto.mediaType),
    mediaType: resourceDto.mediaType ?? null,
    size: resourceDto.size,
    createdAt: new Date(resourceDto.createdAt),
    childrenCount: resourceDto.childrenCount,
    deletedAt: resourceDto.deletedAt !== null ? new Date(resourceDto.deletedAt) : null,
    archivedAt: resourceDto.archivedAt !== null ? new Date(resourceDto.archivedAt) : null,
    // Note: if the parentId is not a requested optional field, the resource is treated as having
    //  no parent (regardless of whether it actually has one or not).
    parentId: resourceDto.parentFolderId ?? null,
    creator:
      resourceDto.creator !== undefined
        ? toDomainSpaceMember({ spaceMember: resourceDto.creator })
        : undefined,
    assignmentId: resourceDto.assignmentId,
    assignmentScore: resourceDto.assignmentScore ?? undefined,
    taskTitle: resourceDto.taskTitle,
    labels: resourceDto.labels !== undefined ? toDomainLabelPage(resourceDto.labels) : undefined,
    children:
      resourceDto.children !== undefined ? toDomainResourcePage(resourceDto.children) : undefined,
    ancestors:
      resourceDto.ancestors !== undefined ? toDomainResourcePage(resourceDto.ancestors) : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toDomainResourceCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainResourceCapabilities(
  capabilitiesDto: ResourceCapabilitiesDto,
): ResourceCapabilities {
  return {
    canComment: toDomainCapability(capabilitiesDto.canComment),
    canAddChildren: toDomainCapability(capabilitiesDto.canAddChildren),
    canMove: toDomainCapability(capabilitiesDto.canMove),
    canArchive: toDomainCapability(capabilitiesDto.canArchive),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
    canRename: toDomainCapability(capabilitiesDto.canRename),
    canAddLabels: toDomainCapability(capabilitiesDto.canAddLabels),
    canRemoveLabels: toDomainCapability(capabilitiesDto.canRemoveLabels),
  };
}

export function toResourceCreationDto(
  creationCmd: ResourceCreationCommand,
  fetchOptions?: ResourceFetchOptions,
): CreateResource$Params {
  return {
    body: {
      assignmentId: creationCmd.assignmentId,
      metadata: {
        resourceName: creationCmd.resourceName,
        parentFolderId: creationCmd.parentFolderId ?? undefined,
      },
      data: creationCmd.blob,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toResourceUpdateDto(
  resourceId: string,
  updateCmd: ResourceUpdateCommand,
  fetchOptions?: ResourceFetchOptions,
): UpdateResource$Params {
  return {
    id: resourceId,
    body: {
      parentFolderId: updateCmd.parentFolderId,
      name: updateCmd.name,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toResourceFetchDto(fetchQuery: ResourceFetchQuery): GetResource$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toResourceListDto(listQuery?: ResourceListQuery): ListResources$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    text_search_query: listQuery.textSearchQuery,
    id_in: listQuery.idIn,
    assignment_in: listQuery.assignmentIdIn,
    media_type: { baseType: listQuery.mediaType },
    name_contains: listQuery.nameContains,
    name: listQuery.name,
    path: listQuery.path?.join('/'),
    full_path: listQuery.fullPath?.join('/'),
    parent_folder_id: listQuery.parentFolderId,
    root_only: listQuery.rootOnly,
    published: listQuery.published,
    created_after: listQuery.createdAfterOrAt?.toISOString(),
    created_before: listQuery.createdBefore?.toISOString(),
    creator_user_id: listQuery.creatorUserId,
    score_gte: listQuery.scoreGreaterThanOrEqualTo,
    score_lt: listQuery.scoreLessThan,
    label_in: listQuery.labelIn,
    sort: toResourceSortRulesDto(listQuery.sortRules),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    sort_labels: toLabelSortRulesDto(listQuery.labelsSortRules),
    labels_limit: listQuery.labelsLimit,
    ancestors_limit: listQuery.ancestorsLimit,
    children_limit: listQuery.childrenLimit,
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toResourceSortRulesDto(
  sortRules?: ResourceSortRule[],
): ResourceSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case ResourceSortField.Depth:
            return ResourceSortFieldDto.Depth;
          case ResourceSortField.Name:
            return ResourceSortFieldDto.Name;
          case ResourceSortField.Size:
            return ResourceSortFieldDto.Size;
          case ResourceSortField.CreatedAt:
            return ResourceSortFieldDto.CreatedAt;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function getFileNameWithExtension(name: string, mediaType?: string): string {
  const resourceExtension = getExtensionForMediaType(mediaType ?? '');
  return resourceExtension ? name + '.' + resourceExtension : name;
}

function toFetchOptionsDto(
  fetchOptions?: ResourceFetchOptions,
): Omit<GetResource$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
    sort_labels: toLabelSortRulesDto(fetchOptions.labelsSortRules),
    labels_limit: fetchOptions.labelsLimit,
    ancestors_limit: fetchOptions.ancestorsLimit,
    sort_children: toResourceSortRulesDto(fetchOptions.childrenSortRules),
    children_limit: fetchOptions.childrenLimit,
  };
}

function toFetchOptionalFieldDto(
  optionalField: ResourceFetchOptionalField,
): ResourceFetchOptionalFieldDto {
  switch (optionalField) {
    case ResourceFetchOptionalField.Creator:
      return ResourceFetchOptionalFieldDto.Creator;
    case ResourceFetchOptionalField.AssignmentId:
      return ResourceFetchOptionalFieldDto.AssignmentId;
    case ResourceFetchOptionalField.AssignmentScore:
      return ResourceFetchOptionalFieldDto.AssignmentScore;
    case ResourceFetchOptionalField.TaskTitle:
      return ResourceFetchOptionalFieldDto.TaskTitle;
    case ResourceFetchOptionalField.Labels:
      return ResourceFetchOptionalFieldDto.Labels;
    case ResourceFetchOptionalField.Children:
      return ResourceFetchOptionalFieldDto.Children;
    case ResourceFetchOptionalField.ParentId:
      return ResourceFetchOptionalFieldDto.ParentId;
    case ResourceFetchOptionalField.Ancestors:
      return ResourceFetchOptionalFieldDto.Ancestors;
    case ResourceFetchOptionalField.AncestorChildren:
      return ResourceFetchOptionalFieldDto.AncestorChildren;
    case ResourceFetchOptionalField.Capabilities:
      return ResourceFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(
  optionalField: ResourceListOptionalField,
): ResourceListOptionalFieldDto {
  switch (optionalField) {
    case ResourceListOptionalField.Creator:
      return ResourceListOptionalFieldDto.Creator;
    case ResourceListOptionalField.AssignmentId:
      return ResourceListOptionalFieldDto.AssignmentId;
    case ResourceListOptionalField.AssignmentScore:
      return ResourceListOptionalFieldDto.AssignmentScore;
    case ResourceListOptionalField.TaskTitle:
      return ResourceListOptionalFieldDto.TaskTitle;
    case ResourceListOptionalField.Labels:
      return ResourceListOptionalFieldDto.Labels;
    case ResourceListOptionalField.Children:
      return ResourceListOptionalFieldDto.Children;
    case ResourceListOptionalField.ParentId:
      return ResourceListOptionalFieldDto.ParentId;
    case ResourceListOptionalField.Ancestors:
      return ResourceListOptionalFieldDto.Ancestors;
    case ResourceListOptionalField.AncestorChildren:
      return ResourceListOptionalFieldDto.AncestorChildren;
  }
}

function toDomainFolderType(folderTypeDto: FolderTypeDto): FolderType {
  switch (folderTypeDto) {
    case FolderTypeDto.Root:
      return FolderType.Root;
    case FolderTypeDto.Home:
      return FolderType.Home;
    case FolderTypeDto.Trash:
      return FolderType.Trash;
    case FolderTypeDto.Archive:
      return FolderType.Archive;
    case FolderTypeDto.UserCreated:
      return FolderType.UserCreated;
  }
}
