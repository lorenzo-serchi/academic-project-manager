/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { TeamMemberSummaryDto } from '../../generated/models/team-member-summary-dto';
import { UserMapper } from '../user/user.mapper';
import { TeamMemberSummary } from '../../../../shared/model/team/team-member-summary';

@Injectable({
  providedIn: 'root',
})
export class TeamMemberMapper {
  private readonly userMapper = inject(UserMapper);

  toDomainSummary(teamMemberSummaryDto: TeamMemberSummaryDto): TeamMemberSummary {
    return {
      user: this.userMapper.toDomainSummary(teamMemberSummaryDto.user),
      leader: teamMemberSummaryDto.leader,
      publishingConsent: teamMemberSummaryDto.publishingConsent,
      joinedAt: new Date(teamMemberSummaryDto.joinedAt),
    };
  }
}
