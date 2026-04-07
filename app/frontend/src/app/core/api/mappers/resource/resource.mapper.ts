import { inject, Injectable } from '@angular/core';
import { Page } from '../../../../shared/model/page';
import { ResourcesPageDto } from '../../generated/models/resources-page-dto';
import { ResourceSummary } from '../../../../shared/model/resource/resource-summary';
import { ResourceSummaryDto } from '../../generated/models/resource-summary-dto';
import { LabelMapper } from '../label/label.mapper';
import { SpaceMemberMapper } from '../space-member/space-member.mapper';
import { ListResourcesQuery } from '../../../../shared/model/resource/list-resources-query';
import { ListResources$Params } from '../../generated/fn/resources/list-resources';
import { PaginationMapper } from '../pagination.mapper';
import { SortRuleMapper } from '../sort-rule.mapper';
import {
  ResourceSortField,
  ResourceSortRule,
} from '../../../../shared/model/resource/resource-sort-rule';
import { ResourceSortRuleDto } from '../../generated/models/resource-sort-rule-dto';
import { ResourceDto, ResourceSortFieldDto } from '../../generated/models';
import { Resource } from '../../../../shared/model/resource/resource';

@Injectable({
  providedIn: 'root',
})
export class ResourceMapper {
  private readonly labelMapper = inject(LabelMapper);
  private readonly spaceMemberMapper = inject(SpaceMemberMapper);
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);
  // private readonly mediaTypeFileExtensionMap: Record<string, string> = {
  //   'application/pdf': '.pdf',
  //   'text/plain': '.txt',
  //   'text/csv': '.csv',
  //   'image/png': '.png',
  //   'image/jpeg': '.jpg',
  //   'application/zip': '.zip',
  //   'application/json': '.json',
  // };
  //
  // private mapResourceName(baseName: string, folder: boolean, mediaType?: string): string {
  //   if (!folder) {
  //     const ext = this.mediaTypeFileExtensionMap[mediaType || ''] ?? undefined;
  //     return ext ? `${baseName}${ext}` : baseName;
  //   } else {
  //     return baseName;
  //   }
  // }

  toDomainPage(pageDto: ResourcesPageDto): Page<ResourceSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(resourceSummaryDto => this.toDomainSummary(resourceSummaryDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(resourceDto: ResourceDto): Resource {
    return {
      id: resourceDto.id,
      path: resourceDto.path,
      name: resourceDto.name,
      folder: resourceDto.folder,
      size: resourceDto.size,
      mediaType: resourceDto.mediaType,
      parentFolder: resourceDto.parentFolder
        ? this.toDomainSummary(resourceDto.parentFolder)
        : undefined,
      childrenResources: this.toDomainPage(resourceDto.childrenResources),
      assignmentId: resourceDto.assignmentId,
      assignmentScore: resourceDto.assignmentScore,
      taskTitle: resourceDto.taskTitle,
      labels: resourceDto.labels.map(l => this.labelMapper.toDomainSummary(l)),
      creator: this.spaceMemberMapper.toDomainSummary(resourceDto.creator),
      createdAt: new Date(resourceDto.createdAt),
    };
  }

  toDomainSummary(resourceSummaryDto: ResourceSummaryDto): ResourceSummary {
    return {
      id: resourceSummaryDto.id,
      path: resourceSummaryDto.path,
      name: resourceSummaryDto.name,
      folder: resourceSummaryDto.folder,
      size: resourceSummaryDto.size,
      mediaType: resourceSummaryDto.mediaType,
      assignmentId: resourceSummaryDto.assignmentId,
      assignmentScore: resourceSummaryDto.assignmentScore,
      taskTitle: resourceSummaryDto.taskTitle,
      labels: resourceSummaryDto.labels.map(l => this.labelMapper.toDomainSummary(l)),
      creator: this.spaceMemberMapper.toDomainSummary(resourceSummaryDto.creator),
      createdAt: new Date(resourceSummaryDto.createdAt),
    };
  }

  toDto(query: ListResourcesQuery | undefined): ListResources$Params | undefined {
    if (query === undefined) return undefined;
    return {
      assignment_in: query.assignment_in,
      created_after: query.created_after?.toISOString(),
      created_before: query.created_before?.toISOString(),
      creator_user_id: query.creator_user_id,
      label_in: query.label_in,
      media_type: { baseType: query.media_type },
      name_contains: query.name_contains,
      parent_folder: query.parent_folder,
      path: query.path,
      published: query.published,
      root_only: query.root_only,
      score_gte: query.score_gte,
      score_lt: query.score_lt,
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(
    sortRules: ResourceSortRule[] | undefined,
  ): ResourceSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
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
}
