/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { AnnouncementMapper } from './announcement.mapper';

describe('AnnouncementMapper', () => {
  let service: AnnouncementMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AnnouncementMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
