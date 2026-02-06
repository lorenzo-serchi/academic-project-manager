/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';
import { ResolveFn } from '@angular/router';

import { spaceResolver } from './space.resolver';
import { Space } from '../../../shared/dto/space/space';

describe('spaceResolver', () => {
  const executeResolver: ResolveFn<Space> = (...resolverParameters) =>
    TestBed.runInInjectionContext(() => spaceResolver(...resolverParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeResolver).toBeTruthy();
  });
});
