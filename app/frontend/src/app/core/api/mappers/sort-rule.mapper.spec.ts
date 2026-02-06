/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { SortRuleMapper } from './sort-rule.mapper';

describe('SortRuleMapper', () => {
  let service: SortRuleMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SortRuleMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
