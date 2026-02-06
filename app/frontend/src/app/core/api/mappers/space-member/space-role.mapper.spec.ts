/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { SpaceRoleMapper } from './space-role.mapper';

describe('SpaceRoleMapper', () => {
  let service: SpaceRoleMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SpaceRoleMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
