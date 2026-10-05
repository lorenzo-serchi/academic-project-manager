/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { ResourceComment } from '../../../types/domain/resource-comment/resource-comment';
import { map, Observable } from 'rxjs';
import { Page } from '../../../types/page';
import { ResourceCommentListQuery } from './query/resource-comment-list-query';
import {
  listComments,
  ListComments$Params,
} from '../../generated/fn/resource-comments/list-comments';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { ResourceCommentCreationCommand } from './command/resource-comment-creation-command';
import {
  createComment,
  CreateComment$Params,
  deleteComment,
  updateComment,
  UpdateComment$Params,
} from '../../generated/functions';
import { ResourceCommentFetchOptions } from './query/resource-comment-fetch-options';
import { ResourceCommentUpdateCommand } from './command/resource-comment-update-command';
import { Api } from '../../generated/api';
import {
  toDomainResourceComment,
  toDomainResourceCommentPage,
  toResourceCommentCreationDto,
  toResourceCommentListDto,
  toResourceCommentUpdateDto,
} from '../../mappers/resource-comment-mapping';

@Injectable({
  providedIn: 'root',
})
export class ResourceCommentService {
  public static readonly textMaxLength =
    openApiSpec.components.schemas.ResourceCommentCreation.properties.text.maxLength;
  private readonly api = inject(Api);

  createResourceComment(
    creationCmd: ResourceCommentCreationCommand,
    fetchOptions?: ResourceCommentFetchOptions,
  ): Observable<ResourceComment> {
    const params: CreateComment$Params = toResourceCommentCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createComment, params).pipe(map(toDomainResourceComment));
  }

  updateResourceComment(
    resourceCommentId: string,
    updateCmd: ResourceCommentUpdateCommand,
    fetchOptions?: ResourceCommentFetchOptions,
  ): Observable<ResourceComment> {
    const params: UpdateComment$Params = toResourceCommentUpdateDto(
      resourceCommentId,
      updateCmd,
      fetchOptions,
    );
    return this.api.invoke(updateComment, params).pipe(map(toDomainResourceComment));
  }

  deleteResourceComment(id: string): Observable<void> {
    return this.api.invoke(deleteComment, { id });
  }

  listResourceComments(listQuery: ResourceCommentListQuery): Observable<Page<ResourceComment>> {
    const params: ListComments$Params | undefined = toResourceCommentListDto(listQuery);
    return this.api.invoke(listComments, params).pipe(map(toDomainResourceCommentPage));
  }
}
