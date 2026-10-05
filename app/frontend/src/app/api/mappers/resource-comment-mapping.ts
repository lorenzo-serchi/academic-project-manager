/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResourceCommentsPageDto } from '../generated/models/resource-comments-page-dto';
import { Page } from '../../types/page';
import { ResourceComment } from '../../types/domain/resource-comment/resource-comment';
import { ResourceCommentResponseDto } from '../generated/models/resource-comment-response-dto';
import { ResourceCommentCreationCommand } from '../services/resource-comment/command/resource-comment-creation-command';
import { ResourceCommentFetchOptions } from '../services/resource-comment/query/resource-comment-fetch-options';
import {
  CreateComment$Params,
  GetComment$Params,
  UpdateComment$Params,
} from '../generated/functions';
import { ResourceCommentUpdateCommand } from '../services/resource-comment/command/resource-comment-update-command';
import { ResourceCommentListQuery } from '../services/resource-comment/query/resource-comment-list-query';
import { ListComments$Params } from '../generated/fn/resource-comments/list-comments';
import { ResourceCommentCapabilitiesDto } from '../generated/models/resource-comment-capabilities-dto';
import { ResourceCommentCapabilities } from '../../types/domain/resource-comment/resource-comment-capabilities';
import { ResourceCommentFetchOptionalField } from '../services/resource-comment/query/resource-comment-fetch-optional-field';
import { ResourceCommentFetchOptionalFieldDto } from '../generated/models/resource-comment-fetch-optional-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toDomainSpaceMember } from './space-member-mapping';

export function toDomainResourceCommentPage(
  pageDto: ResourceCommentsPageDto,
): Page<ResourceComment> {
  return toDomainPage(pageDto, resourceCommentDto =>
    toDomainResourceComment({ resourceComment: resourceCommentDto }),
  );
}

export function toDomainResourceComment({
  resourceComment: resourceCommentDto,
  capabilities: capabilitiesDto,
}: ResourceCommentResponseDto): ResourceComment {
  return {
    id: resourceCommentDto.id,
    text: resourceCommentDto.text,
    creator: toDomainSpaceMember({ spaceMember: resourceCommentDto.creator }),
    createdAt: new Date(resourceCommentDto.createdAt),
    modifiedAt:
      resourceCommentDto.modifiedAt !== null ? new Date(resourceCommentDto.modifiedAt) : null,
    capabilities:
      capabilitiesDto !== undefined
        ? toDomainResourceCommentCapabilities(capabilitiesDto)
        : undefined,
  };
}

export function toDomainResourceCommentCapabilities(
  capabilitiesDto: ResourceCommentCapabilitiesDto,
): ResourceCommentCapabilities {
  return {
    canChangeText: toDomainCapability(capabilitiesDto.canChangeText),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
  };
}

export function toResourceCommentCreationDto(
  creationCmd: ResourceCommentCreationCommand,
  fetchOptions?: ResourceCommentFetchOptions,
): CreateComment$Params {
  return {
    body: {
      resourceId: creationCmd.resourceId,
      text: creationCmd.text,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toResourceCommentUpdateDto(
  resourceCommentId: string,
  updateCmd: ResourceCommentUpdateCommand,
  fetchOptions?: ResourceCommentFetchOptions,
): UpdateComment$Params {
  return {
    id: resourceCommentId,
    body: {
      text: updateCmd.text,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toResourceCommentListDto(
  listQuery?: ResourceCommentListQuery,
): ListComments$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    resource_id: listQuery.resourceId,
    ...toPaginationOptionsDto(listQuery),
  };
}

function toFetchOptionsDto(
  fetchOptions?: ResourceCommentFetchOptions,
): Omit<GetComment$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: ResourceCommentFetchOptionalField,
): ResourceCommentFetchOptionalFieldDto {
  switch (optionalField) {
    case ResourceCommentFetchOptionalField.Capabilities:
      return ResourceCommentFetchOptionalFieldDto.Capabilities;
  }
}
