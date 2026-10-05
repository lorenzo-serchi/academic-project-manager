/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { map } from 'rxjs';
import { SpaceMemberService } from '../../../api/domain/space-members/space-member.service';
import { SpaceMemberSummary } from '../../../../shared/dto/space-member/space-member-summary';

export const spaceMembersResolver: ResolveFn<SpaceMemberSummary[]> = route => {
  const spaceMembersService = inject(SpaceMemberService);
  const spaceId = route.parent?.paramMap.get('id');
  if (!spaceId) throw new Error('Missing route param: id');
  return spaceMembersService
    .listSpaceMembers({ space_id_in: [spaceId] })
    .pipe(map(page => page.items ?? []));
};
