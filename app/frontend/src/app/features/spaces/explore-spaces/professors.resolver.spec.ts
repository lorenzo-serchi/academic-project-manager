/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';
import { ResolveFn } from '@angular/router';

import { professorsResolver } from './professors.resolver';
import { UserSummary } from '../../../shared/dto/user/user-summary';
import { Page } from '../../../shared/dto/page';

describe('professorsResolver', () => {
  const executeResolver: ResolveFn<Page<UserSummary>> = (...resolverParameters) =>
    TestBed.runInInjectionContext(() => professorsResolver(...resolverParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeResolver).toBeTruthy();
  });
});
