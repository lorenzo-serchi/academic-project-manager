/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { FaqMapper } from './faq.mapper';

describe('FaqMapper', () => {
  let service: FaqMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(FaqMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
