/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { UserRoleMapper } from './user-role.mapper';

describe('UserRoleMapper', () => {
  let service: UserRoleMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UserRoleMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
