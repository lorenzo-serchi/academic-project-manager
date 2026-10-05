/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpacesResponseDto } from '../generated/models/spaces-response-dto';
import { Spaces } from '../../types/domain/space/spaces';
import { SpaceResponseDto } from '../generated/models/space-response-dto';
import { Space } from '../../types/domain/space/space';
import { SpaceCreationCommand } from '../services/space/command/space-creation-command';
import { SpaceFetchOptions } from '../services/space/query/space-fetch-options';
import { CreateSpace$Params } from '../generated/fn/spaces/create-space';
import { SpaceUpdateCommand } from '../services/space/command/space-update-command';
import { UpdateSpace$Params } from '../generated/fn/spaces/update-space';
import { SpaceFetchQuery } from '../services/space/query/space-fetch-query';
import { GetSpace$Params, GetSpaceCapabilities$Params } from '../generated/functions';
import { SpaceListQuery } from '../services/space/query/space-list-query';
import { ListSpaces$Params } from '../generated/fn/spaces/list-spaces';
import { SpaceCapabilitiesFetchQuery } from '../services/space/query/space-capabilities-fetch-query';
import { SpaceCapabilitiesDto } from '../generated/models/space-capabilities-dto';
import { SpaceCapabilities } from '../../types/domain/space/space-capabilities';
import { SpaceStatisticsDto } from '../generated/models/space-statistics-dto';
import { SpaceStatistics } from '../../types/domain/space-statistics/space-statistics';
import {
  SpaceFetchOptionalField,
  SpaceListOptionalField,
} from '../services/space/query/space-optional-field';
import { SpaceFetchOptionalFieldDto } from '../generated/models/space-fetch-optional-field-dto';
import { SpaceListOptionalFieldDto } from '../generated/models/space-list-optional-field-dto';
import { SpaceSortField, SpaceSortRule } from '../services/space/query/space-sort-rule';
import { SpaceSortRuleDto } from '../generated/models/space-sort-rule-dto';
import { SpaceSortFieldDto } from '../generated/models/space-sort-field-dto';
import { SpaceCapabilityCategory } from '../services/space/query/space-capability-category';
import { SpaceCapabilityCategoryDto } from '../generated/models/space-capability-category-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toDomainSpaceMember } from './space-member-mapping';
import { toDomainUser } from './user-mapping';
import { SpacePreferences } from '../../types/domain/space/space-preferences';
import { SpacePreferencesDto } from '../generated/models/space-preferences-dto';

export function toDomainSpacePage({
  spacesPage: spacesPageDto,
  capabilities: capabilitiesDto,
}: SpacesResponseDto): Spaces {
  return {
    page: toDomainPage(spacesPageDto, spaceDto => toDomainSpace({ space: spaceDto })),
    capabilities: {
      canCreateSpace: toDomainCapability(capabilitiesDto.canCreateSpace),
    },
  };
}

export function toDomainSpace({
  space: spaceDto,
  capabilities: capabilitiesDto,
}: SpaceResponseDto): Space {
  return {
    id: spaceDto.id,
    name: spaceDto.name,
    description: spaceDto.description,
    discoverable: spaceDto.discoverable,
    locked: spaceDto.locked,
    createdAt: new Date(spaceDto.createdAt),
    membership: (() => {
      if (spaceDto.membership === undefined) return undefined;
      if (spaceDto.membership === null) return null;
      return toDomainSpaceMember({ spaceMember: spaceDto.membership });
    })(),
    organizer:
      spaceDto.organizer !== undefined ? toDomainUser({ user: spaceDto.organizer }) : undefined,
    statistics:
      spaceDto.statistics !== undefined ? toDomainStatistics(spaceDto.statistics) : undefined,
    preferences:
      spaceDto.preferences !== undefined ? toDomainPreferences(spaceDto.preferences) : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toDomainSpaceCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainSpaceCapabilities(
  capabilitiesDto: SpaceCapabilitiesDto,
): SpaceCapabilities {
  return {
    canJoin:
      capabilitiesDto.membershipCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.membershipCapabilities.canJoin)
        : undefined,
    canRejoin:
      capabilitiesDto.membershipCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.membershipCapabilities.canRejoin)
        : undefined,
    canLeave:
      capabilitiesDto.membershipCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.membershipCapabilities.canLeave)
        : undefined,
    canChangeCandidatePassword:
      capabilitiesDto.updateCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.updateCapabilities.canChangeCandidatePassword)
        : undefined,
    canChangeAdvisorPassword:
      capabilitiesDto.updateCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.updateCapabilities.canChangeAdvisorPassword)
        : undefined,
    canChangeName:
      capabilitiesDto.updateCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.updateCapabilities.canChangeName)
        : undefined,
    canChangeDescription:
      capabilitiesDto.updateCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.updateCapabilities.canChangeDescription)
        : undefined,
    canUnlock:
      capabilitiesDto.updateCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.updateCapabilities.canLock)
        : undefined,
    canShow:
      capabilitiesDto.updateCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.updateCapabilities.canShow)
        : undefined,
    canHide:
      capabilitiesDto.updateCapabilities !== undefined
        ? toDomainCapability(capabilitiesDto.updateCapabilities.canHide)
        : undefined,
    canCreateLabel:
      capabilitiesDto.canCreateLabel !== undefined
        ? toDomainCapability(capabilitiesDto.canCreateLabel)
        : undefined,
    canCreateDraftedTask:
      capabilitiesDto.canCreateDraftedTask !== undefined
        ? toDomainCapability(capabilitiesDto.canCreateDraftedTask)
        : undefined,
    canCreateNonDraftedTask:
      capabilitiesDto.canCreateNonDraftedTask !== undefined
        ? toDomainCapability(capabilitiesDto.canCreateNonDraftedTask)
        : undefined,
    canCreateTeam:
      capabilitiesDto.canCreateTeam !== undefined
        ? toDomainCapability(capabilitiesDto.canCreateTeam)
        : undefined,
    canCreateAnnouncement:
      capabilitiesDto.canCreateAnnouncement !== undefined
        ? toDomainCapability(capabilitiesDto.canCreateAnnouncement)
        : undefined,
  };
}

export function toSpaceCreationDto(
  creationCmd: SpaceCreationCommand,
  fetchOptions?: SpaceFetchOptions,
): CreateSpace$Params {
  return {
    body: {
      name: creationCmd.name,
      advisorPassword: creationCmd.advisorPassword,
      candidatePassword: creationCmd.candidatePassword,
      description: creationCmd.description,
      discoverable: creationCmd.discoverable,
      locked: creationCmd.locked,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toSpaceUpdateDto(
  id: string,
  updateCmd: SpaceUpdateCommand,
  fetchOptions?: SpaceFetchOptions,
): UpdateSpace$Params {
  return {
    id: id,
    body: {
      name: updateCmd.name,
      description: updateCmd.description,
      discoverable: updateCmd.discoverable,
      locked: updateCmd.locked,
      preferences: {
        allowTaskProposal: updateCmd.allowTaskProposals,
        teamMembershipsLimit: updateCmd.teamMembershipsLimit,
      },
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toSpaceFetchDto(fetchQuery: SpaceFetchQuery): GetSpace$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toSpaceListDto(listQuery?: SpaceListQuery): ListSpaces$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    text_search_query: listQuery.textSearchQuery,
    name_contains: listQuery.nameContains,
    created_after: listQuery.createdAfterOrAt?.toISOString(),
    created_before: listQuery.createdBefore?.toISOString(),
    organizer_user_id_in: listQuery.organizerUserIdIn,
    member: listQuery.userIsMember,
    locked: listQuery.locked,
    discoverable: listQuery.discoverable,
    sort: toSpaceSortRulesDto(listQuery.sortRules),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    description_summary_cutoff: listQuery.descriptionSummaryCutoff,
    description_headline_min_words: listQuery.descriptionHeadlineOptions?.headlineMinWords,
    description_headline_max_words: listQuery.descriptionHeadlineOptions?.headlineMaxWords,
    description_headline_max_fragments: listQuery.descriptionHeadlineOptions?.headlineMaxFragments,
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toSpaceFetchCapabilitiesDto(
  capabilitiesFetchQuery: SpaceCapabilitiesFetchQuery,
): GetSpaceCapabilities$Params {
  return {
    id: capabilitiesFetchQuery.spaceId,
    category: capabilitiesFetchQuery.capabilityCategoriesToFetch.map(toCapabilityCategoryDto),
  };
}

export function toSpaceSortRulesDto(sortRules?: SpaceSortRule[]): SpaceSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case SpaceSortField.Name:
            return SpaceSortFieldDto.Name;
          case SpaceSortField.CreatedAt:
            return SpaceSortFieldDto.CreatedAt;
          case SpaceSortField.MembersCount:
            return SpaceSortFieldDto.MembersCount;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function toDomainStatistics(statisticsDto: SpaceStatisticsDto): SpaceStatistics {
  return {
    announcements: statisticsDto.announcements,
    labels: statisticsDto.labels,
    members: statisticsDto.members,
    faqs:
      statisticsDto.faqs !== undefined
        ? {
            total: statisticsDto.faqs.total,
            notDrafted: statisticsDto.faqs.notDrafted,
            drafted: statisticsDto.faqs.drafted,
          }
        : undefined,
    tasks:
      statisticsDto.tasks !== undefined
        ? {
            total: statisticsDto.tasks.total,
            drafted: statisticsDto.tasks.drafted,
            available: statisticsDto.tasks.available,
            requested: statisticsDto.tasks.requested,
            assigned: statisticsDto.tasks.assigned,
          }
        : undefined,
    teams:
      statisticsDto.teams !== undefined
        ? {
            total: statisticsDto.teams.total,
            unverified: statisticsDto.teams.unverified,
            verified: statisticsDto.teams.verified,
            active: statisticsDto.teams.active,
            retired: statisticsDto.teams.retired,
          }
        : undefined,
    assignments:
      statisticsDto.assignments !== undefined
        ? {
            total: statisticsDto.assignments.total,
            active: statisticsDto.assignments.active,
            archived: statisticsDto.assignments.archived,
            published: statisticsDto.assignments.published,
          }
        : undefined,
  };
}

function toDomainPreferences(preferencesDto: SpacePreferencesDto): SpacePreferences {
  return {
    allowTaskProposal: preferencesDto.allowTaskProposal,
    teamMembershipsLimit: preferencesDto.teamMembershipsLimit,
  };
}

function toFetchOptionsDto(
  fetchOptions?: SpaceFetchOptions,
): Omit<GetSpace$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: SpaceFetchOptionalField,
): SpaceFetchOptionalFieldDto {
  switch (optionalField) {
    case 'preferences':
      return SpaceFetchOptionalFieldDto.Preferences;
    case 'canCreateLabel_capability':
      return SpaceFetchOptionalFieldDto.LabelCapabilities;
    case 'membership':
      return SpaceFetchOptionalFieldDto.Membership;
    case 'organizer':
      return SpaceFetchOptionalFieldDto.Organizer;
    case 'announcements_statistics':
      return SpaceFetchOptionalFieldDto.AnnouncementStats;
    case 'labels_statistics':
      return SpaceFetchOptionalFieldDto.LabelStats;
    case 'members_statistics':
      return SpaceFetchOptionalFieldDto.MemberStats;
    case 'faqs_statistics':
      return SpaceFetchOptionalFieldDto.FaqStats;
    case 'tasks_statistics':
      return SpaceFetchOptionalFieldDto.TaskStats;
    case 'teams_statistics':
      return SpaceFetchOptionalFieldDto.TeamStats;
    case 'assignments_statistics':
      return SpaceFetchOptionalFieldDto.AssignmentStats;
    case 'canJoin_capability':
      return SpaceFetchOptionalFieldDto.MembershipCapabilities;
    case 'canRejoin_capability':
      return SpaceFetchOptionalFieldDto.MembershipCapabilities;
    case 'canLeave_capability':
      return SpaceFetchOptionalFieldDto.MembershipCapabilities;
    case 'canChangeCandidatePassword_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canChangeAdvisorPassword_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canChangeName_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canChangeDescription_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canUnlock_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canLock_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canShow_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canHide_capability':
      return SpaceFetchOptionalFieldDto.UpdateCapabilities;
    case 'canCreateDraftedTask_capability':
      return SpaceFetchOptionalFieldDto.TaskCapabilities;
    case 'canCreateNonDraftedTask_capability':
      return SpaceFetchOptionalFieldDto.TaskCapabilities;
    case 'canCreateTeam_capability':
      return SpaceFetchOptionalFieldDto.TeamCapabilities;
    case 'canCreateAnnouncement_capability':
      return SpaceFetchOptionalFieldDto.AnnouncementCapabilities;
  }
}

function toListOptionalFieldDto(optionalField: SpaceListOptionalField): SpaceListOptionalFieldDto {
  switch (optionalField) {
    case 'preferences':
      return SpaceListOptionalFieldDto.Preferences;
    case 'membership':
      return SpaceListOptionalFieldDto.Membership;
    case 'organizer':
      return SpaceListOptionalFieldDto.Organizer;
    case 'announcements_statistics':
      return SpaceListOptionalFieldDto.AnnouncementStats;
    case 'labels_statistics':
      return SpaceListOptionalFieldDto.LabelStats;
    case 'members_statistics':
      return SpaceListOptionalFieldDto.MemberStats;
    case 'faqs_statistics':
      return SpaceListOptionalFieldDto.FaqStats;
    case 'tasks_statistics':
      return SpaceListOptionalFieldDto.TaskStats;
    case 'teams_statistics':
      return SpaceListOptionalFieldDto.TeamStats;
    case 'assignments_statistics':
      return SpaceListOptionalFieldDto.AssignmentStats;
  }
}

function toCapabilityCategoryDto(
  capabilityCategory: SpaceCapabilityCategory,
): SpaceCapabilityCategoryDto {
  switch (capabilityCategory) {
    case SpaceCapabilityCategory.Membership:
      return SpaceCapabilityCategoryDto.Membership;
    case SpaceCapabilityCategory.Update:
      return SpaceCapabilityCategoryDto.Update;
    case SpaceCapabilityCategory.Label:
      return SpaceCapabilityCategoryDto.Label;
    case SpaceCapabilityCategory.Task:
      return SpaceCapabilityCategoryDto.Task;
    case SpaceCapabilityCategory.Team:
      return SpaceCapabilityCategoryDto.Team;
    case SpaceCapabilityCategory.Announcement:
      return SpaceCapabilityCategoryDto.Announcement;
    case SpaceCapabilityCategory.Faq:
      return SpaceCapabilityCategoryDto.Faq;
  }
}
