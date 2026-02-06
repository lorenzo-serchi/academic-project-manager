/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { PaginationMapper } from './pagination.mapper';

describe('PaginationMapper', () => {
  let service: PaginationMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PaginationMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
