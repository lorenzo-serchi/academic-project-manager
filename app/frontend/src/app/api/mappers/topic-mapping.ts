/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicsPageDto } from '../generated/models/topics-page-dto';
import { Page } from '../../types/page';
import { Topic } from '../../types/domain/topic/topic';
import { TopicResponseDto } from '../generated/models/topic-response-dto';
import { TopicCreationCommand } from '../services/topic/command/topic-creation-command';
import { TopicFetchOptions } from '../services/topic/query/topic-fetch-options';
import { CreateTopic$Params } from '../generated/fn/topics/create-topic';
import { TopicFetchQuery } from '../services/topic/query/topic-fetch-query';
import { GetTopic$Params } from '../generated/functions';
import { TopicListQuery } from '../services/topic/query/topic-list-query';
import { ListTopics$Params } from '../generated/fn/topics/list-topics';
import { TopicCapabilitiesDto } from '../generated/models/topic-capabilities-dto';
import { TopicCapabilities } from '../../types/domain/topic/topic-capabilities';
import { TopicFetchOptionalField } from '../services/topic/query/topic-fetch-optional-field';
import { TopicFetchOptionalFieldDto } from '../generated/models/topic-fetch-optional-field-dto';
import { TopicListOptionalField } from '../services/topic/query/topic-list-optional-field';
import { TopicListOptionalFieldDto } from '../generated/models/topic-list-optional-field-dto';
import { TopicSortField, TopicSortRule } from '../services/topic/query/topic-sort-rule';
import { TopicSortRuleDto } from '../generated/models/topic-sort-rule-dto';
import { TopicSortFieldDto } from '../generated/models/topic-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { TopicUrgency } from '../../types/domain/topic/topic-urgency';
import { TopicUrgencyDto } from '../generated/models/topic-urgency-dto';
import { toDomainSpaceMember } from './space-member-mapping';
import { toDomainLabelPage, toLabelSortRulesDto } from './label-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toDomainTopicMessagePage, toTopicMessageSortRulesDto } from './topic-message-mapping';

export function toDomainTopicPage(pageDto: TopicsPageDto): Page<Topic> {
  return toDomainPage(pageDto, topicDto => toDomainTopic({ topic: topicDto }));
}

export function toDomainTopic({
  topic: topicDto,
  capabilities: capabilitiesDto,
}: TopicResponseDto): Topic {
  return {
    id: topicDto.id,
    title: topicDto.title,
    body: topicDto.body,
    urgency: toDomainTopicUrgency(topicDto.urgency),
    locked: topicDto.locked,
    createdAt: new Date(topicDto.createdAt),
    modifiedAt: topicDto.modifiedAt !== null ? new Date(topicDto.modifiedAt) : null,
    lastActiveAt: new Date(topicDto.lastActiveAt),
    messageCount: topicDto.messageCount,
    creator:
      topicDto.creator !== undefined
        ? toDomainSpaceMember({ spaceMember: topicDto.creator })
        : undefined,
    labels: topicDto.labels !== undefined ? toDomainLabelPage(topicDto.labels) : undefined,
    rootMessages:
      topicDto.rootMessages !== undefined
        ? toDomainTopicMessagePage(topicDto.rootMessages)
        : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toTopicDomainCapabilities(capabilitiesDto) : undefined,
  };
}

export function toTopicDomainCapabilities(
  capabilitiesDto: TopicCapabilitiesDto,
): TopicCapabilities {
  return {
    canPost: toDomainCapability(capabilitiesDto.canPost),
    canChangeTitle: toDomainCapability(capabilitiesDto.canChangeTitle),
    canChangeBody: toDomainCapability(capabilitiesDto.canChangeBody),
    canChangeUrgency: toDomainCapability(capabilitiesDto.canChangeUrgency),
    canLock: toDomainCapability(capabilitiesDto.canLock),
    canUnlock: toDomainCapability(capabilitiesDto.canUnlock),
    canAddLabels: toDomainCapability(capabilitiesDto.canAddLabels),
    canRemoveLabels: toDomainCapability(capabilitiesDto.canRemoveLabels),
  };
}

export function toTopicCreationDto(
  creationCmd: TopicCreationCommand,
  fetchOptions?: TopicFetchOptions,
): CreateTopic$Params {
  return {
    body: {
      assignmentId: creationCmd.assignmentId,
      body: creationCmd.body,
      labelIds: creationCmd.labelIds,
      title: creationCmd.title,
      urgency:
        creationCmd.urgency !== undefined ? toTopicUrgencyDto(creationCmd.urgency) : undefined,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toTopicFetchDto(fetchQuery: TopicFetchQuery): GetTopic$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toTopicListDto(listQuery?: TopicListQuery): ListTopics$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    text_search_query: listQuery.textSearchQuery,
    assignment_id_in: listQuery.assignmentIdIn,
    urgency_gte: listQuery.urgencyGte ? toTopicUrgencyDto(listQuery.urgencyGte) : undefined,
    urgency_lt: listQuery.urgencyLt ? toTopicUrgencyDto(listQuery.urgencyLt) : undefined,
    active_after: listQuery.activeAfterOrAt?.toISOString(),
    active_before: listQuery.activeBefore?.toISOString(),
    created_after: listQuery.createdAfterOrAt?.toISOString(),
    created_before: listQuery.createdBefore?.toISOString(),
    label_id_in: listQuery.labelIdIn,
    sort: toTopicSortRulesDto(listQuery.sortRules),
    sort_root_messages: toTopicMessageSortRulesDto(listQuery.rootMessagesSortRules),
    root_messages_limit: listQuery.rootMessagesLimit,
    sort_labels: toLabelSortRulesDto(listQuery.labelsSortRules),
    labels_limit: listQuery.labelsLimit,
    body_summary_cutoff: listQuery.bodySummaryCutoff,
    body_headline_min_words: listQuery.bodyHeadlineOptions?.headlineMinWords,
    body_headline_max_words: listQuery.bodyHeadlineOptions?.headlineMaxWords,
    body_headline_max_fragments: listQuery.bodyHeadlineOptions?.headlineMaxFragments,
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toTopicSortRulesDto(sortRules?: TopicSortRule[]): TopicSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case TopicSortField.LastActiveAt:
            return TopicSortFieldDto.LastActiveAt;
          case TopicSortField.CreatedAt:
            return TopicSortFieldDto.CreatedAt;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function toFetchOptionsDto(
  fetchOptions?: TopicFetchOptions,
): Omit<GetTopic$Params, 'id'> | undefined {
  return {
    include: fetchOptions?.fieldsToInclude?.map(toFetchOptionalFieldDto),
    labels_limit: fetchOptions?.labelsLimit,
    sort_labels: toLabelSortRulesDto(fetchOptions?.labelsSortRules),
    root_messages_limit: fetchOptions?.rootMessagesLimit,
    sort_root_messages: toTopicMessageSortRulesDto(fetchOptions?.rootMessagesSortRules),
  };
}

function toFetchOptionalFieldDto(
  optionalField: TopicFetchOptionalField,
): TopicFetchOptionalFieldDto {
  switch (optionalField) {
    case TopicFetchOptionalField.Creator:
      return TopicFetchOptionalFieldDto.Creator;
    case TopicFetchOptionalField.Labels:
      return TopicFetchOptionalFieldDto.Labels;
    case TopicFetchOptionalField.RootMessages:
      return TopicFetchOptionalFieldDto.RootMessages;
    case TopicFetchOptionalField.Capabilities:
      return TopicFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(optionalField: TopicListOptionalField): TopicListOptionalFieldDto {
  switch (optionalField) {
    case TopicListOptionalField.Creator:
      return TopicListOptionalFieldDto.Creator;
    case TopicListOptionalField.Labels:
      return TopicListOptionalFieldDto.Labels;
    case TopicListOptionalField.RootMessages:
      return TopicListOptionalFieldDto.RootMessages;
  }
}

function toTopicUrgencyDto(urgency: TopicUrgency): TopicUrgencyDto {
  switch (urgency) {
    case TopicUrgency.Low:
      return TopicUrgencyDto.High;
    case TopicUrgency.Normal:
      return TopicUrgencyDto.Normal;
    case TopicUrgency.High:
      return TopicUrgencyDto.High;
  }
}

function toDomainTopicUrgency(urgencyDto: TopicUrgencyDto): TopicUrgency {
  switch (urgencyDto) {
    case TopicUrgencyDto.Low:
      return TopicUrgency.High;
    case TopicUrgencyDto.Normal:
      return TopicUrgency.Normal;
    case TopicUrgencyDto.High:
      return TopicUrgency.High;
  }
}
