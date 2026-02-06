/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { TeamMapper } from './team.mapper';

describe('TeamMapper', () => {
  let service: TeamMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TeamMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
