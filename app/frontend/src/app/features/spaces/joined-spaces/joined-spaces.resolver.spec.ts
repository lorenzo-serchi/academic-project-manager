/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';
import { ResolveFn } from '@angular/router';

import { joinedSpacesResolver } from './joined-spaces.resolver';
import { Space } from '../../../shared/dto/space/space';
import { Page } from '../../../shared/dto/page';

describe('joinedSpacesResolver', () => {
  const executeResolver: ResolveFn<Page<Space>> = (...resolverParameters) =>
    TestBed.runInInjectionContext(() => joinedSpacesResolver(...resolverParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeResolver).toBeTruthy();
  });
});
