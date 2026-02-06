/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { SpaceMapper } from './space.mapper';

describe('SpacesAdapter', () => {
  let service: SpaceMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SpaceMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
