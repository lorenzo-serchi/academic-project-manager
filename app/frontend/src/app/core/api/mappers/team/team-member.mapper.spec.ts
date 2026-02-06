/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { TeamMemberMapper } from './team-member.mapper';

describe('TeamMemberMapper', () => {
  let service: TeamMemberMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TeamMemberMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
