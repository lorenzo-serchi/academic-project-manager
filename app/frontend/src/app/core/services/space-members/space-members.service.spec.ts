/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { SpaceMembersService } from './space-members.service';

describe('SpaceMembersService', () => {
  let service: SpaceMembersService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SpaceMembersService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
