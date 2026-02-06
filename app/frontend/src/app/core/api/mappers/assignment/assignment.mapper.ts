/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { AssignmentSummaryDto } from '../../generated/models/assignment-summary-dto';
import { TeamMapper } from '../team/team.mapper';
import { AssignmentSummary } from '../../../../shared/model/assignment/assignment-summary';

@Injectable({
  providedIn: 'root',
})
export class AssignmentMapper {
  private readonly teamMapper = inject(TeamMapper);

  toDomainSummary(assignmentSummaryDto: AssignmentSummaryDto): AssignmentSummary {
    return {
      id: assignmentSummaryDto.id,
      team: this.teamMapper.toDomainSummary(assignmentSummaryDto.team),
      progress: assignmentSummaryDto.progress,
      published: assignmentSummaryDto.published,
      scoreValue: assignmentSummaryDto.score?.value,
      scoreHonors: assignmentSummaryDto.score?.honors,
      lastActiveAt: new Date(assignmentSummaryDto.lastActiveAt),
    };
  }
}
