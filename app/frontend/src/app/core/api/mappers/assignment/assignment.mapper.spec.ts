/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { AssignmentMapper } from './assignment.mapper';

describe('AssignmentMapper', () => {
  let service: AssignmentMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AssignmentMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
