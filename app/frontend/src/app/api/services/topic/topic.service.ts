/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Page } from '../../../types/page';
import { TopicListQuery } from './query/topic-list-query';
import { listTopics, ListTopics$Params } from '../../generated/fn/topics/list-topics';
import { Topic } from '../../../types/domain/topic/topic';
import { TopicCreationCommand } from './command/topic-creation-command';
import { createTopic, CreateTopic$Params } from '../../generated/fn/topics/create-topic';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { TopicFetchOptions } from './query/topic-fetch-options';
import { getTopic, GetTopic$Params } from '../../generated/functions';
import { TopicFetchQuery } from './query/topic-fetch-query';
import { Api } from '../../generated/api';
import {
  toDomainTopic,
  toDomainTopicPage,
  toTopicCreationDto,
  toTopicFetchDto,
  toTopicListDto,
} from '../../mappers/topic-mapping';

@Injectable({
  providedIn: 'root',
})
export class TopicService {
  // FIXME [performance] [before-prod] importing the whole OpenAPI spec causes an unacceptable
  //  increase in bundle size
  public static readonly titleMaxLength =
    openApiSpec.components.schemas.TopicCreation.properties.title.maxLength;
  public static readonly bodyMaxLength =
    openApiSpec.components.schemas.TopicCreation.properties.body.maxLength;
  private readonly api = inject(Api);

  createTopic(
    creationCmd: TopicCreationCommand,
    fetchOptions?: TopicFetchOptions,
  ): Observable<Topic> {
    const params: CreateTopic$Params = toTopicCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createTopic, params).pipe(map(toDomainTopic));
  }

  getTopic(fetchQuery: TopicFetchQuery): Observable<Topic> {
    const params: GetTopic$Params = toTopicFetchDto(fetchQuery);
    return this.api.invoke(getTopic, params).pipe(map(toDomainTopic));
  }

  listTopics(listQuery?: TopicListQuery): Observable<Page<Topic>> {
    const params: ListTopics$Params | undefined = toTopicListDto(listQuery);
    return this.api.invoke(listTopics, params).pipe(map(toDomainTopicPage));
  }
}
