/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { UserMapper } from './user.mapper';

describe('UserMapper', () => {
  let service: UserMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UserMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
