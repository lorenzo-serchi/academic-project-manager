/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { TopicMessage } from '../../../types/domain/topic-message/topic-message';
import { TopicMessageListQuery } from './query/topic-message-list-query';
import { Page } from '../../../types/page';
import { TopicMessageCreationCommand } from './command/topic-message-creation-command';
import { listMessages, ListMessages$Params } from '../../generated/fn/topic-messages/list-messages';
import { CreateMessage$Params } from '../../generated/fn/topic-messages/create-message';
import { TopicMessageFetchOptions } from './query/topic-message-fetch-options';
import { Api } from '../../generated/api';
import {
  toDomainTopicMessage,
  toDomainTopicMessagePage,
  toTopicMessageCreationDto,
  toTopicMessageListDto,
} from '../../mappers/topic-message-mapping';
import { createMessage } from '../../generated/functions';

@Injectable({
  providedIn: 'root',
})
export class TopicMessageService {
  private readonly api = inject(Api);

  createTopicMessage(
    creationCmd: TopicMessageCreationCommand,
    fetchOptions?: TopicMessageFetchOptions,
  ): Observable<TopicMessage> {
    const params: CreateMessage$Params = toTopicMessageCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createMessage, params).pipe(map(toDomainTopicMessage));
  }

  listTopicMessages(listQuery: TopicMessageListQuery): Observable<Page<TopicMessage>> {
    const params: ListMessages$Params | undefined = toTopicMessageListDto(listQuery);
    return this.api.invoke(listMessages, params).pipe(map(toDomainTopicMessagePage));
  }
}
