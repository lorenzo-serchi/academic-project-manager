/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Injectable } from '@angular/core';
import { SpaceRoleDto } from '../../generated/models/space-role-dto';
import { JoinSpaceRequestRoleDto } from '../../generated/models/join-space-request-role-dto';
import { JoinSpaceRole } from '../../../../shared/model/space-member/join-space-role';
import { SpaceRole } from '../../../../shared/model/space-member/space-role';

@Injectable({
  providedIn: 'root',
})
export class SpaceRoleMapper {
  toDomain(spaceRoleDto: SpaceRoleDto): SpaceRole {
    switch (spaceRoleDto) {
      case SpaceRoleDto.Advisor:
        return SpaceRole.Advisor;
      case SpaceRoleDto.Organizer:
        return SpaceRole.Organizer;
      case SpaceRoleDto.Candidate:
        return SpaceRole.Candidate;
    }
  }

  toJoinSpaceRoleDto(joinSpaceRole: JoinSpaceRole): JoinSpaceRequestRoleDto {
    switch (joinSpaceRole) {
      case JoinSpaceRole.Advisor:
        return JoinSpaceRequestRoleDto.Advisor;
      case JoinSpaceRole.Candidate:
        return JoinSpaceRequestRoleDto.Candidate;
    }
  }

  toDto(spaceRole: SpaceRole | undefined): SpaceRoleDto | undefined {
    switch (spaceRole) {
      case SpaceRole.Organizer:
        return SpaceRoleDto.Organizer;
      case SpaceRole.Advisor:
        return SpaceRoleDto.Advisor;
      case SpaceRole.Candidate:
        return SpaceRoleDto.Candidate;
      case undefined:
        return undefined;
    }
  }
}
