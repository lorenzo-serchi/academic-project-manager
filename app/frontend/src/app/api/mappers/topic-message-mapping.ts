/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicMessagesPageDto } from '../generated/models/topic-messages-page-dto';
import { Page } from '../../types/page';
import { TopicMessage } from '../../types/domain/topic-message/topic-message';
import { TopicMessageResponseDto } from '../generated/models/topic-message-response-dto';
import { TopicMessageCreationCommand } from '../services/topic-message/command/topic-message-creation-command';
import { TopicMessageFetchOptions } from '../services/topic-message/query/topic-message-fetch-options';
import { CreateMessage$Params } from '../generated/fn/topic-messages/create-message';
import { TopicMessageListQuery } from '../services/topic-message/query/topic-message-list-query';
import { ListMessages$Params } from '../generated/fn/topic-messages/list-messages';
import {
  TopicMessageSortField,
  TopicMessageSortRule,
} from '../services/topic-message/query/topic-message-sort-rule';
import { TopicMessageCapabilitiesDto } from '../generated/models/topic-message-capabilities-dto';
import { TopicMessageCapabilities } from '../../types/domain/topic-message/topic-message-capabilities';
import { GetMessage$Params } from '../generated/functions';
import { TopicMessageFetchOptionalField } from '../services/topic-message/query/topic-message-fetch-optional-field';
import { TopicMessageFetchOptionalFieldDto } from '../generated/models/topic-message-fetch-optional-field-dto';
import { TopicMessageSortRuleDto } from '../generated/models/topic-message-sort-rule-dto';
import { TopicMessageSortFieldDto } from '../generated/models/topic-message-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainSpaceMember } from './space-member-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';

export function toDomainTopicMessagePage(pageDto: TopicMessagesPageDto): Page<TopicMessage> {
  return toDomainPage(pageDto, topicMessageDto =>
    toDomainTopicMessage({ message: topicMessageDto }),
  );
}

export function toDomainTopicMessage({
  message: messageDto,
  capabilities: capabilitiesDto,
}: TopicMessageResponseDto): TopicMessage {
  return {
    id: messageDto.id,
    text: messageDto.text,
    createdAt: new Date(messageDto.createdAt),
    creator: toDomainSpaceMember({ spaceMember: messageDto.creator }),
    modifiedAt: messageDto.modifiedAt != null ? new Date(messageDto.modifiedAt) : null,
    parentMessageId: messageDto.parentMessageId,
    replyCount: messageDto.replyCount,
    capabilities:
      capabilitiesDto !== undefined ? toDomainTopicMessageCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainTopicMessageCapabilities(
  capabilitiesDto: TopicMessageCapabilitiesDto,
): TopicMessageCapabilities {
  return {
    canChangeText: toDomainCapability(capabilitiesDto.canChangeText),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
    canReply: toDomainCapability(capabilitiesDto.canReply),
  };
}

export function toTopicMessageCreationDto(
  creationCmd: TopicMessageCreationCommand,
  fetchOptions?: TopicMessageFetchOptions,
): CreateMessage$Params {
  return {
    body: {
      topicId: creationCmd.topicId,
      text: creationCmd.text,
      parentMessageId: creationCmd.parentMessageId,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toTopicMessageListDto(
  listQuery?: TopicMessageListQuery,
): ListMessages$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    parent_message: listQuery.parentMessageId,
    topic_id: listQuery.topicId,
    sort: toTopicMessageSortRulesDto(listQuery.sort),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toTopicMessageSortRulesDto(
  sortRules?: TopicMessageSortRule[],
): TopicMessageSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case TopicMessageSortField.CreatedAt:
            return TopicMessageSortFieldDto.CreatedAt;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function toFetchOptionsDto(
  fetchOptions?: TopicMessageFetchOptions,
): Omit<GetMessage$Params, 'id'> | undefined {
  return {
    include: fetchOptions?.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: TopicMessageFetchOptionalField,
): TopicMessageFetchOptionalFieldDto {
  switch (optionalField) {
    case TopicMessageFetchOptionalField.Capabilities:
      return TopicMessageFetchOptionalFieldDto.Capabilities;
  }
}
