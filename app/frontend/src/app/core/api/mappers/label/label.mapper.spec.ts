/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { LabelMapper } from './label.mapper';

describe('LabelMapper', () => {
  let service: LabelMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LabelMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
