/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { SpaceMemberMapper } from './space-member.mapper';

describe('SpaceMemberMapper', () => {
  let service: SpaceMemberMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SpaceMemberMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
