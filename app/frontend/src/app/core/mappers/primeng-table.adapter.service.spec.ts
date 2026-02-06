/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';

import { PrimeNgTableAdapterService } from './prime-ng-table-adapter.service';

describe('PrimengTableAdapterService', () => {
  let service: PrimeNgTableAdapterService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PrimeNgTableAdapterService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
